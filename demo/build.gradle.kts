plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
}

kotlin {
    jvm {
        withJava()
    }

    sourceSets {
        jvmMain.dependencies {
            implementation(compose.desktop.currentOs)
            implementation(compose.material3)
            implementation(project(":audio-analysis-core"))
            implementation(project(":audio-analysis-wav"))
        }
    }
}

compose.desktop {
    application {
        mainClass = "com.maximillions.audio.analysis.demo.MainKt"
    }
}
