pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "audio-analysis"

include(":audio-analysis-core")
include(":audio-analysis-wav")
include(":audio-analysis-compose")
include(":demo")
