plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.detekt)
}
kotlin { jvmToolchain(17) }
dependencies { testImplementation(libs.junit) }

detekt {
    buildUponDefaultConfig = true
    config.setFrom(rootProject.files("tools/quality/detekt.yml"))
}
