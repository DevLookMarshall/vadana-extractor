package ir.vadana.extractor.core

import okhttp3.Call
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.internal.tls.OkHostnameVerifier
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.URI
import java.net.URLDecoder
import java.security.SecureRandom
import java.security.cert.CertificateException
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.zip.ZipFile
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLException
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

data class Recording(
    val host: String,
    val recId: String,
    val token: String
) {
    val baseUrl: String get() = "$host/$recId/"
}

data class RedirectDecision(
    val nextUrl: HttpUrl,
    val sameOrigin: Boolean
)

object RedirectPolicy {
    fun isSameOrigin(origin: HttpUrl, target: HttpUrl): Boolean {
        return origin.scheme.equals(target.scheme, ignoreCase = true) &&
            origin.host.equals(target.host, ignoreCase = true) &&
            origin.port == target.port
    }

    fun evaluate(
        origin: HttpUrl,
        current: HttpUrl,
        locationHeader: String,
        allowLoopbackForTest: Boolean = false
    ): RedirectDecision {
        val resolved = current.resolve(locationHeader)
            ?: throw IOException("آدرس تغییر مسیر نامعتبر است.")

        // Strictly block HTTPS -> HTTP downgrade redirects
        if (current.scheme.equals("https", ignoreCase = true) &&
            resolved.scheme.equals("http", ignoreCase = true)
        ) {
            throw SecurityException("تغییر مسیر ناامن از HTTPS به HTTP مسدود شد.")
        }

        val targetUri = resolved.toUri()
        if (!allowLoopbackForTest && !RecordingParser.isSafePublicHost(targetUri)) {
            throw SecurityException("تغییر مسیر به دامنه غیرمجاز مسدود شد: ${targetUri.host}")
        }

        val sameOrigin = isSameOrigin(origin, resolved)
        val sanitizedUrl = if (!sameOrigin && resolved.queryParameter("session") != null) {
            resolved.newBuilder().removeAllQueryParameters("session").build()
        } else {
            resolved
        }
        return RedirectDecision(nextUrl = sanitizedUrl, sameOrigin = sameOrigin)
    }
}

object RecordingParser {
    private val DOMAIN_RE = Regex("[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)+")
    private val IPV4_RE = Regex("""\d+(\.\d+){3}""")
    private val REC_ID_RE = Regex("[A-Za-z0-9_-]+")
    private val TOKEN_RE = Regex("[A-Za-z0-9]*")
    private val EVENT_SCO_RE = Regex("""eventSco\s*=\s*['"](\d+)['"]""")
    private val SCO_RE = Regex("""<sco[\s>][^>]*sco-id="(\d+)"(.*?)</sco>""", RegexOption.DOT_MATCHES_ALL)
    private val URL_PATH_RE = Regex("""<url-path>/([^<>/]+)/</url-path>""")

    fun parseRecordingUrl(rawUrl: String): Recording {
        val trimmed = rawUrl.trim()
        val withScheme = if (trimmed.startsWith("http://", true) || trimmed.startsWith("https://", true)) {
            trimmed
        } else {
            "https://$trimmed"
        }
        val uri = URI(withScheme)
        val portPart = if (uri.port != -1) ":${uri.port}" else ""
        val host = "${uri.scheme}://${uri.host}$portPart"
        val recId = (uri.path ?: "").trim('/').split('/').lastOrNull { it.isNotEmpty() } ?: ""
        val token = parseQuery(uri.rawQuery)["session"].orEmpty()
        return Recording(host = host, recId = recId, token = token)
    }

    fun isSafePublicHost(uri: URI): Boolean {
        if (uri.scheme != "http" && uri.scheme != "https") return false
        val hostname = uri.host ?: return false
        if (hostname.equals("localhost", true) ||
            hostname.endsWith(".local", true) ||
            hostname.endsWith(".internal", true) ||
            hostname.endsWith(".lan", true) ||
            hostname.startsWith("[")
        ) return false
        if (IPV4_RE.matches(hostname)) {
            return isPublicIpv4(hostname)
        }
        return DOMAIN_RE.matches(hostname)
    }

    fun isValidRecording(rec: Recording): Boolean {
        val uri = try { URI(rec.host) } catch (_: Exception) { return false }
        if (!isSafePublicHost(uri)) return false
        return REC_ID_RE.matches(rec.recId) && TOKEN_RE.matches(rec.token)
    }

    private fun isPublicIpv4(host: String): Boolean {
        val parts = host.split(".")
        if (parts.size != 4) return false
        val nums = parts.mapNotNull { it.toIntOrNull() }
        if (nums.size != 4 || nums.any { it !in 0..255 }) return false
        if (nums[0] == 10 || nums[0] == 127 || nums[0] == 0) return false
        if (nums[0] == 192 && nums[1] == 168) return false
        if (nums[0] == 172 && nums[1] in 16..31) return false
        if (nums[0] == 169 && nums[1] == 254) return false
        return true
    }

    fun parseQuery(query: String?): Map<String, String> {
        if (query.isNullOrBlank()) return emptyMap()
        val map = mutableMapOf<String, String>()
        for (pair in query.split("&")) {
            val idx = pair.indexOf('=')
            if (idx > 0) {
                val k = URLDecoder.decode(pair.substring(0, idx), "UTF-8")
                val v = URLDecoder.decode(pair.substring(idx + 1), "UTF-8")
                map.putIfAbsent(k, v)
            }
        }
        return map
    }

    fun pickNewestArchivePath(scoContentsXml: String): String? {
        var bestId = -1L
        var bestPath: String? = null
        for (m in SCO_RE.findAll(scoContentsXml)) {
            val sid = m.groupValues[1].toLongOrNull() ?: continue
            val up = URL_PATH_RE.find(m.groupValues[2])?.groupValues?.get(1) ?: continue
            if (sid > bestId) {
                bestId = sid
                bestPath = up
            }
        }
        return bestPath
    }

    fun resolveRoomRecording(rec: Recording, allowLegacySsl: Boolean = false): String? {
        val client = ConnectClient(rec.host, rec.token, allowLegacySsl = allowLegacySsl)
        return try {
            val page = client.getText("/${rec.recId}/?proto=true") ?: return null
            val scoId = EVENT_SCO_RE.find(page)?.groupValues?.get(1) ?: return null
            val xml = client.getText("/api/xml?action=sco-contents&sco-id=$scoId&filter-icon=archive") ?: return null
            pickNewestArchivePath(xml)
        } catch (_: Exception) {
            null
        }
    }
}

class ConnectClient internal constructor(
    host: String,
    private val token: String,
    allowLegacySsl: Boolean = false,
    private val allowLoopbackForTest: Boolean = false
) {
    constructor(host: String, token: String, allowLegacySsl: Boolean = false) :
        this(host, token, allowLegacySsl, allowLoopbackForTest = false)

    private val baseHost = host.trimEnd('/')
    private val originUrl: HttpUrl = baseHost.toHttpUrlOrNull()
        ?: throw IllegalArgumentException("آدرس میزبان نامعتبر است: $baseHost")
    private val http: OkHttpClient = if (allowLegacySsl) {
        buildScopedLegacySslClient(originUrl.host)
    } else {
        buildStandardClient()
    }
    private val cancelled = AtomicBoolean(false)

    @Volatile
    private var activeCall: Call? = null

    fun cancel() {
        cancelled.set(true)
        activeCall?.cancel()
    }

    private fun checkNotCancelled() {
        if (cancelled.get() || Thread.currentThread().isInterrupted) {
            throw IOException("عملیات توسط کاربر متوقف شد.")
        }
    }

    private fun fullUrl(path: String): String {
        val p = if (path.startsWith("/")) path else "/$path"
        val u = "$baseHost$p"
        if (token.isEmpty()) return u
        val sep = if ('?' in u) "&" else "?"
        return "$u${sep}session=$token"
    }

    private fun buildRequest(url: HttpUrl, includeSessionCookie: Boolean): Request {
        val builder = Request.Builder()
            .url(url)
            .header("User-Agent", "Mozilla/5.0")
        if (includeSessionCookie && token.isNotEmpty()) {
            builder.header("Cookie", "BREEZESESSION=$token")
        }
        return builder.build()
    }

    private fun executeWithSafeRedirects(path: String, maxRedirects: Int = 5): Response {
        var currentUrl: HttpUrl = fullUrl(path).toHttpUrlOrNull()
            ?: throw IOException("آدرس نامعتبر است: $path")
        var hops = 0
        while (true) {
            checkNotCancelled()
            val sameOrigin = RedirectPolicy.isSameOrigin(originUrl, currentUrl)
            val req = buildRequest(currentUrl, includeSessionCookie = sameOrigin)
            val call = http.newCall(req)
            activeCall = call
            val resp = try {
                call.execute()
            } catch (e: SSLException) {
                throw RuntimeException(
                    "خطای گواهی SSL سرور (${e.message ?: "TLS"}). اگر از معتبر بودن سرور دانشگاه مطمئن هستید، گزینه «سازگاری با گواهی SSL دانشگاهی» را فعال کنید.",
                    e
                )
            } finally {
                if (activeCall === call) activeCall = null
            }

            if (resp.code in setOf(301, 302, 303, 307, 308)) {
                val loc = resp.header("Location")
                resp.close()
                if (loc.isNullOrBlank() || hops >= maxRedirects) {
                    throw IOException("تعداد تغییر مسیرهای سرور بیش از حد مجاز است.")
                }
                val decision = RedirectPolicy.evaluate(
                    origin = originUrl,
                    current = currentUrl,
                    locationHeader = loc,
                    allowLoopbackForTest = allowLoopbackForTest
                )
                currentUrl = decision.nextUrl
                hops++
                continue
            }
            return resp
        }
    }

    fun getText(path: String): String? {
        executeWithSafeRedirects(path).use { resp ->
            if (!resp.isSuccessful) return null
            return resp.body?.string()
        }
    }

    fun downloadToFile(
        path: String,
        destFile: File,
        onProgress: ((Long, Long) -> Unit)? = null
    ): Boolean {
        executeWithSafeRedirects(path).use { resp ->
            if (!resp.isSuccessful) return false
            val ct = resp.header("Content-Type").orEmpty().lowercase()
            if ("text/html" in ct) return false
            val body = resp.body ?: return false
            val total = body.contentLength()
            destFile.parentFile?.mkdirs()
            val partFile = File(destFile.parentFile, "${destFile.name}.part")
            try {
                body.byteStream().use { input ->
                    FileOutputStream(partFile).use { out ->
                        val buf = ByteArray(65536)
                        var got = 0L
                        while (true) {
                            checkNotCancelled()
                            val n = input.read(buf)
                            if (n <= 0) break
                            out.write(buf, 0, n)
                            got += n
                            onProgress?.invoke(got, total)
                        }
                    }
                }
                if (partFile.length() <= 0L) {
                    partFile.delete()
                    return false
                }
                if (destFile.exists()) destFile.delete()
                if (!partFile.renameTo(destFile)) {
                    partFile.copyTo(destFile, overwrite = true)
                    partFile.delete()
                }
                return destFile.length() > 0L
            } catch (e: Exception) {
                partFile.delete()
                throw e
            }
        }
    }

    fun downloadPackage(
        recId: String,
        destZip: File,
        attempts: Int = 3,
        onProgress: ((Long, Long) -> Unit)? = null
    ): File {
        val path = "/$recId/output/$recId.zip?download=zip"
        var lastError: Exception? = null
        for (attempt in 1..attempts) {
            checkNotCancelled()
            val partZip = File(destZip.parentFile, "${destZip.name}.part")
            try {
                executeWithSafeRedirects(path).use { resp ->
                    if (resp.code != 200) {
                        throw RuntimeException("دانلود پکیج ناموفق بود (HTTP ${resp.code}). ممکن است لینک منقضی شده باشد.")
                    }
                    val body = resp.body ?: throw RuntimeException("پاسخ سرور خالی است.")
                    val total = body.contentLength()
                    destZip.parentFile?.mkdirs()
                    body.byteStream().use { input ->
                        FileOutputStream(partZip).use { out ->
                            val buf = ByteArray(65536)
                            var got = 0L
                            var checkedHeader = false
                            while (true) {
                                checkNotCancelled()
                                val n = input.read(buf)
                                if (n <= 0) break
                                if (!checkedHeader) {
                                    checkedHeader = true
                                    if (n < 2 || buf[0] != 'P'.code.toByte() || buf[1] != 'K'.code.toByte()) {
                                        throw RuntimeException("فایل دریافتی پکیج معتبر نیست (احتمالاً صفحه لاگین برگشته یا session منقضی شده).")
                                    }
                                }
                                out.write(buf, 0, n)
                                got += n
                                onProgress?.invoke(got, total)
                            }
                        }
                    }
                    if (destZip.exists()) destZip.delete()
                    if (!partZip.renameTo(destZip)) {
                        partZip.copyTo(destZip, overwrite = true)
                        partZip.delete()
                    }
                    return destZip
                }
            } catch (e: Exception) {
                partZip.delete()
                lastError = e
                if (cancelled.get() || Thread.currentThread().isInterrupted) throw e
                if (e is SecurityException) throw e
                if (e is RuntimeException && (
                        e.message?.contains("HTTP") == true ||
                        e.message?.contains("معتبر نیست") == true ||
                        e.message?.contains("SSL") == true
                    )
                ) throw e
                if (attempt < attempts) {
                    Thread.sleep(2000L * attempt)
                }
            }
        }
        throw lastError ?: RuntimeException("خطا در دانلود پکیج")
    }

    companion object {
        private fun buildStandardClient(): OkHttpClient {
            return OkHttpClient.Builder()
                .connectTimeout(25, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .followRedirects(false)
                .followSslRedirects(false)
                .build()
        }

        /**
         * Preserves strict RFC 2818 hostname verification (OkHostnameVerifier) AND restricts
         * legacy certificate acceptance strictly to the single user-chosen originHost.
         */
        internal fun buildScopedHostnameVerifier(originHost: String): HostnameVerifier {
            return HostnameVerifier { hostname, session ->
                if (!hostname.equals(originHost, ignoreCase = true)) {
                    false
                } else {
                    OkHostnameVerifier.verify(hostname, session)
                }
            }
        }

        private fun buildScopedLegacySslClient(originHost: String): OkHttpClient {
            val legacyChainTrust = arrayOf<TrustManager>(object : X509TrustManager {
                override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) {
                    throw CertificateException("Client certificates are not supported")
                }

                override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) {
                    if (chain.isNullOrEmpty()) {
                        throw CertificateException("Empty server certificate chain")
                    }
                }

                override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
            })
            val sslContext = SSLContext.getInstance("TLS").apply {
                init(null, legacyChainTrust, SecureRandom())
            }
            return OkHttpClient.Builder()
                .sslSocketFactory(sslContext.socketFactory, legacyChainTrust[0] as X509TrustManager)
                .hostnameVerifier(buildScopedHostnameVerifier(originHost))
                .connectTimeout(25, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .followRedirects(false)
                .followSslRedirects(false)
                .build()
        }
    }
}

fun ZipFile.readTextOrNull(name: String): String? {
    val entry = getEntry(name) ?: return null
    return getInputStream(entry).bufferedReader(Charsets.UTF_8).use { it.readText() }
}

fun ZipFile.extractEntryTo(name: String, dest: File): Boolean {
    val entry = getEntry(name) ?: return false
    dest.parentFile?.mkdirs()
    getInputStream(entry).use { input ->
        FileOutputStream(dest).use { out ->
            input.copyTo(out, 65536)
        }
    }
    return true
}
