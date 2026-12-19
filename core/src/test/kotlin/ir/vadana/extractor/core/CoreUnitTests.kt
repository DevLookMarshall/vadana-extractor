package ir.vadana.extractor.core

import java.io.File
import java.io.FileOutputStream
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CoreUnitTests {

    @Test
    fun parseAndValidateRecordingUrls() {
        val valid = RecordingParser.parseRecordingUrl("https://vadavc13.ec.iau.ir/plygkbgc91zwe/?session=breez12345")
        assertEquals("https://vadavc13.ec.iau.ir", valid.host)
        assertEquals("plygkbgc91zwe", valid.recId)
        assertEquals("breez12345", valid.token)
        assertTrue(RecordingParser.isValidRecording(valid))

        val localhost = RecordingParser.parseRecordingUrl("https://localhost/p123/")
        assertFalse(RecordingParser.isValidRecording(localhost))

        val privateIp = RecordingParser.parseRecordingUrl("http://192.168.1.5/p123/")
        assertFalse(RecordingParser.isValidRecording(privateIp))

        val loopback = RecordingParser.parseRecordingUrl("http://127.0.0.1/p123/")
        assertFalse(RecordingParser.isValidRecording(loopback))
    }

    @Test
    fun zipSafetyRejectsPathTraversalAndAcceptsValidZip() {
        val tmpDir = Files.createTempDirectory("vadana_zip_test").toFile()
        try {
            val badZip = File(tmpDir, "bad.zip")
            ZipOutputStream(FileOutputStream(badZip)).use { zos ->
                zos.putNextEntry(ZipEntry("../evil.txt"))
                zos.write("x".toByteArray())
                zos.closeEntry()
            }
            ZipFile(badZip).use { zf ->
                assertFailsWith<SecurityException> {
                    FileSafety.validateZip(zf)
                }
            }

            val goodZip = File(tmpDir, "good.zip")
            ZipOutputStream(FileOutputStream(goodZip)).use { zos ->
                zos.putNextEntry(ZipEntry("indexstream.xml"))
                zos.write("<root/>".toByteArray())
                zos.closeEntry()
            }
            ZipFile(goodZip).use { zf ->
                FileSafety.validateZip(zf)
            }
        } finally {
            tmpDir.deleteRecursively()
        }
    }

    @Test
    fun uniqueFileAvoidsOverwritingExistingFile() {
        val tmpDir = Files.createTempDirectory("vadana_unique_test").toFile()
        try {
            val first = FileSafety.uniqueFile(tmpDir, "lesson_video.mp4")
            assertEquals("lesson_video.mp4", first.name)
            first.writeText("v1")

            val second = FileSafety.uniqueFile(tmpDir, "lesson_video.mp4")
            assertEquals("lesson_video_2.mp4", second.name)
            second.writeText("v2")

            val third = FileSafety.uniqueFile(tmpDir, "lesson_video.mp4")
            assertEquals("lesson_video_3.mp4", third.name)
        } finally {
            tmpDir.deleteRecursively()
        }
    }

    @Test
    fun whiteboardParserSeparatesPdfOverlayFromStandaloneWhiteboard() {
        val tmpDir = Files.createTempDirectory("vadana_wb_test").toFile()
        try {
            val zip = File(tmpDir, "rec.zip")
            val ftXml = """
                <root>
                <Message time="100"><Array><String><![CDATA[setContentSo]]></String><name><![CDATA[ctID]]></name><newValue><![CDATA[5]]></newValue></Array></Message>
                <Message time="150"><Array><String><![CDATA[setPdfContentSo]]></String><String><![CDATA[tPgNum-0]]></String></Array></Message>
                <Message time="200"><Array><String><![CDATA[set_WB_So_0]]></String><code><![CDATA[change]]></code><name><![CDATA[1]]></name><newValue><type><![CDATA[pencil]]></type><x><![CDATA[10]]></x><y><![CDATA[10]]></y><width><![CDATA[100]]></width><height><![CDATA[100]]></height><depth><![CDATA[1]]></depth><pts><x><![CDATA[0]]></x><y><![CDATA[0]]></y><x><![CDATA[1]]></x><y><![CDATA[1]]></y></pts></newValue></Array></Message>
                <Message time="500"><Array><String><![CDATA[setContentSo]]></String><name><![CDATA[ctID]]></name><newValue><![CDATA[7]]></newValue></Array></Message>
                <Message time="600"><Array><String><![CDATA[set_WB_So_0]]></String><code><![CDATA[change]]></code><name><![CDATA[2]]></name><newValue><type><![CDATA[pencil]]></type><x><![CDATA[20]]></x><y><![CDATA[20]]></y><width><![CDATA[50]]></width><height><![CDATA[50]]></height><depth><![CDATA[1]]></depth><pts><x><![CDATA[0]]></x><y><![CDATA[0]]></y><x><![CDATA[1]]></x><y><![CDATA[1]]></y></pts></newValue></Array></Message>
                </root>
            """.trimIndent()
            ZipOutputStream(FileOutputStream(zip)).use { zos ->
                zos.putNextEntry(ZipEntry("ftcontent1.xml"))
                zos.write(ftXml.toByteArray(Charsets.UTF_8))
                zos.closeEntry()
            }
            ZipFile(zip).use { zf ->
                val wb = WhiteboardParser.loadFromPackage(zf)
                assertTrue(wb.hasExplicitContentSwitching)
                assertEquals(2, wb.pages.size)
                assertTrue(wb.pages.any { it.boardId == "pdf:5" && it.isPdfOverlay })
                assertTrue(wb.pages.any { it.boardId == "wb:7" && !it.isPdfOverlay })
            }
        } finally {
            tmpDir.deleteRecursively()
        }
    }

    @Test
    fun timelineCoreParsesStreamsAndSmartSummaryHandlesIncludedAudio() {
        val xml = """
            <Message><startTime><![CDATA[1200]]></startTime><streamId><![CDATA[1]]></streamId><streamName><![CDATA[/cameraVoip_0_1]]></streamName><streamPublisherID><![CDATA[p1]]></streamPublisherID><streamType><![CDATA[cameraVoip]]></streamType></Message>
            <Message><startTime><![CDATA[5000]]></startTime><streamId><![CDATA[2]]></streamId><streamName><![CDATA[/screenshare_1_2]]></streamName><streamPublisherID><![CDATA[p1]]></streamPublisherID><streamType><![CDATA[screenshare]]></streamType></Message>
        """.trimIndent()
        val streams = TimelineCore.parseStreams(xml)
        assertEquals(2, streams.size)
        assertEquals("cameraVoip_0_1", streams[0].name)
        assertEquals(1200L, streams[0].startMs)
        assertEquals("screenshare", streams[1].type)

        val tmpDir = Files.createTempDirectory("vadana_smart_test").toFile()
        try {
            val mp4 = File(tmpDir, "class_video.mp4").apply { writeBytes(ByteArray(2048)) }
            val summary = SmartDownloadSummary.build(
                videoFile = mp4,
                rawSlideFiles = emptyList(),
                whiteboardPdfFile = null,
                audioFile = null,
                audioIncludedInVideo = true
            )
            assertEquals(SmartItemState.SAVED, summary.items[0].state)
            assertEquals(SmartItemState.NOT_AVAILABLE, summary.items[1].state)
            assertEquals(SmartItemState.INCLUDED_IN_VIDEO, summary.items[3].state)
        } finally {
            tmpDir.deleteRecursively()
        }
    }
}
