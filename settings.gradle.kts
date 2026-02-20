pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

rootProject.name = "distributed-tracing-demo"

include(
    "api-gateway",
    "service-a",
    "service-b"
)
