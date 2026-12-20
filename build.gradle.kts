// Temporary security remediation for AGP's transitive build-tool dependencies.
// Root script classpath only: never force versions in app/module configurations.
// Remove overrides once upstream AGP resolves fixed versions without them.
buildscript {
    configurations.named("classpath") {
        resolutionStrategy.force(
            "com.google.guava:guava:33.7.2-jre",
            "org.apache.commons:commons-lang3:3.18.0",
            "org.bitbucket.b_c:jose4j:0.9.6",
            "org.bouncycastle:bcpkix-jdk18on:1.85",
            "org.bouncycastle:bcprov-jdk18on:1.85",
            "org.bouncycastle:bcutil-jdk18on:1.85",
            "org.jdom:jdom2:2.0.6.1",
        )
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
}

// Temporary Android Lint tool-only remediation; never affect runtime dependencies.
configure(listOf(project(":app"), project(":core:designsystem"), project(":feature:home"), project(":core:data"))) {
    configurations.configureEach {
        if (name == "androidLintTool") {
            resolutionStrategy.force(
                "com.google.guava:guava:33.7.2-jre",
                "org.apache.commons:commons-lang3:3.18.0",
                "org.apache.httpcomponents:httpclient:4.5.14",
                "org.bouncycastle:bcpkix-jdk18on:1.85",
                "org.bouncycastle:bcprov-jdk18on:1.85",
                "org.bouncycastle:bcutil-jdk18on:1.85",
            )
        }
    }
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
    val sources = listOf("app/src", "core/domain/src", "core/data/src", "core/designsystem/src", "feature/home/src")
    args("--input", sources.joinToString(",") { rootProject.file(it).absolutePath })
    args("--config", rootProject.file("tools/quality/detekt.yml").absolutePath)
    args("--build-upon-default-config")
    args("--base-path", rootProject.projectDir.absolutePath)
    // Nonzero exit code fails CI; no baseline or ignoreFailures.
}
