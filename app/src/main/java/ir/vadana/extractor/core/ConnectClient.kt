package ir.vadana.extractor.core

import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.net.URI
import java.net.URLDecoder
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit
import java.util.zip.ZipFile
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

data class Recording(
    val host: String,
    val recId: String,
    val token: String
) {
    val baseUrl: String get() = "$host/$recId/"
}

object RecordingParser {
    private val DOMAIN_RE = Regex("[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)+")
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

    fun isValidRecording(rec: Recording): Boolean {
        val uri = try { URI(rec.host) } catch (_: Exception) { return false }
        if (uri.scheme != "http" && uri.scheme != "https") return false
        val hostname = uri.host ?: return false
        if (hostname.equals("localhost", true) ||
            hostname.endsWith(".local", true) ||
            hostname.endsWith(".internal", true) ||
            hostname.endsWith(".lan", true)
        ) return false
        if (!DOMAIN_RE.matches(hostname) && !isPublicIpv4(hostname)) return false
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

    fun resolveRoomRecording(rec: Recording): String? {
        val client = ConnectClient(rec.host, rec.token)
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

class ConnectClient(
    host: String,
    private val token: String
) {
    private val baseHost = host.trimEnd('/')
    private val http: OkHttpClient = buildInsecureClient()

    private fun fullUrl(path: String): String {
        val p = if (path.startsWith("/")) path else "/$path"
        val u = "$baseHost$p"
        if (token.isEmpty()) return u
        val sep = if ('?' in u) "&" else "?"
        return "$u${sep}session=$token"
    }

    private fun request(path: String): Request {
        val builder = Request.Builder()
            .url(fullUrl(path))
            .header("User-Agent", "Mozilla/5.0")
        if (token.isNotEmpty()) {
            builder.header("Cookie", "BREEZESESSION=$token")
        }
        return builder.build()
    }

    fun getText(path: String): String? {
        http.newCall(request(path)).execute().use { resp ->
            if (!resp.isSuccessful) return null
            return resp.body?.string()
        }
    }

    fun downloadToFile(
        path: String,
        destFile: File,
        onProgress: ((Long, Long) -> Unit)? = null
    ): Boolean {
        http.newCall(request(path)).execute().use { resp ->
            if (!resp.isSuccessful) return false
            val ct = resp.header("Content-Type").orEmpty().lowercase()
            if ("text/html" in ct) return false
            val body = resp.body ?: return false
            val total = body.contentLength()
            destFile.parentFile?.mkdirs()
            body.byteStream().use { input ->
                FileOutputStream(destFile).use { out ->
                    val buf = ByteArray(65536)
                    var got = 0L
                    while (true) {
                        val n = input.read(buf)
                        if (n <= 0) break
                        out.write(buf, 0, n)
                        got += n
                        onProgress?.invoke(got, total)
                    }
                }
            }
            return destFile.length() > 0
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
            try {
                http.newCall(request(path)).execute().use { resp ->
                    if (resp.code != 200) {
                        throw RuntimeException("دانلود پکیج ناموفق بود (HTTP ${resp.code}). ممکن است لینک منقضی شده باشد.")
                    }
                    val body = resp.body ?: throw RuntimeException("پاسخ سرور خالی است.")
                    val total = body.contentLength()
                    destZip.parentFile?.mkdirs()
                    body.byteStream().use { input ->
                        FileOutputStream(destZip).use { out ->
                            val buf = ByteArray(65536)
                            var got = 0L
                            var checkedHeader = false
                            while (true) {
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
                    return destZip
                }
            } catch (e: Exception) {
                lastError = e
                if (e is RuntimeException && e.message?.contains("HTTP") == true) throw e
                if (e is RuntimeException && e.message?.contains("معتبر نیست") == true) throw e
                if (attempt < attempts) {
                    Thread.sleep(2000L * attempt)
                }
            }
        }
        throw lastError ?: RuntimeException("خطا در دانلود پکیج")
    }

    companion object {
        private fun buildInsecureClient(): OkHttpClient {
            val trustAll = arrayOf<TrustManager>(object : X509TrustManager {
                override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
                override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
                override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
            })
            val sslContext = SSLContext.getInstance("TLS").apply {
                init(null, trustAll, SecureRandom())
            }
            return OkHttpClient.Builder()
                .sslSocketFactory(sslContext.socketFactory, trustAll[0] as X509TrustManager)
                .hostnameVerifier { _, _ -> true }
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(300, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .followRedirects(true)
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
