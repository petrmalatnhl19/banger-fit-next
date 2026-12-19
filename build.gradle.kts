plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
}

/*
 * Isolate stable Detekt's parser from the AGP/Gradle plugin classpath.
 * Existing source rules and default configuration remain enforced.
 */
val detekt by configurations.creating {
    isCanBeResolved = true
    isCanBeConsumed = false
}
dependencies {
    add(detekt.name, libs.detekt.cli)
}
tasks.register<JavaExec>("detektFoundation") {
    group = "verification"
    description = "Run Detekt against all foundation module source sets."
    classpath = detekt
    mainClass.set("io.gitlab.arturbosch.detekt.cli.Main")
    val sources = listOf("app/src", "core/domain/src", "core/designsystem/src", "feature/home/src")
    args("--input", sources.joinToString(",") { rootProject.file(it).absolutePath })
    args("--config", rootProject.file("tools/quality/detekt.yml").absolutePath)
    args("--build-upon-default-config")
    args("--base-path", rootProject.projectDir.absolutePath)
    // Nonzero exit code fails CI; no baseline or ignoreFailures.
}
