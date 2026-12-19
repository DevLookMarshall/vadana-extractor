import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.compose")
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(project(":core"))
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation(compose.materialIconsExtended)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.8.1")
    implementation("org.apache.pdfbox:pdfbox:3.0.3")
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
}

compose.desktop {
    application {
        mainClass = "ir.vadana.extractor.desktop.MainKt"
        jvmArgs(
            "-XX:+UseG1GC",
            "-XX:MaxHeapFreeRatio=25",
            "-XX:MinHeapFreeRatio=10",
            "-XX:SoftRefLRUPolicyMSPerMB=0",
            "-Xmx768m"
        )

        nativeDistributions {
            targetFormats(TargetFormat.Msi, TargetFormat.Deb)
            packageName = "VadanaExtractor"
            packageVersion = "1.9.2"
            description = "استخراج ویدیو، وایت‌بورد و اسلاید از کلاس‌های ضبط‌شده وادانا و Adobe Connect"
            vendor = "coldmehti"
            copyright = "© 2026 coldmehti"

            modules(
                "java.desktop",
                "java.logging",
                "java.naming",
                "java.xml",
                "jdk.crypto.ec",
                "java.management"
            )

            appResourcesRootDir.set(project.layout.projectDirectory.dir("resources"))

            windows {
                menuGroup = "Vadana Extractor"
                shortcut = true
                dirChooser = true
                perUserInstall = true
                upgradeUuid = "8d9e7b1c-4a3f-4e6a-9c2d-1f5b8e3a7c4d"
                val ico = project.file("src/main/resources/app_icon.ico")
                if (ico.exists()) {
                    iconFile.set(ico)
                }
            }
        }
    }
}
