/*
 * Copyright (c) 2024, LlemonDuck <napkinorton@gmail.com>
 * All rights reserved.
 */
import java.io.ByteArrayOutputStream
import net.runelite.gradle.assemble.AssembleTask
import net.runelite.gradle.index.IndexTask

plugins {
    java
    `java-library`
    `maven-publish`
    pmd
    alias(libs.plugins.lombok)

    id("net.runelite.runelite-gradle-plugin.assemble")
    id("net.runelite.runelite-gradle-plugin.index")
    id("net.runelite.runelite-gradle-plugin.jarsign")
}

lombok.version = libs.versions.lombok.get()

java {
    withJavadocJar()
    withSourcesJar()
}

val voidJar = file("../libs/void-634.jar")
require(voidJar.exists()) { "void-634.jar not found at ${voidJar.absolutePath}" }

dependencies {
    api("net.runelite:runelite-api:${project.version}")
    annotationProcessor("net.runelite:runelite-api:${project.version}")

    implementation(project(":jshell"))
    compileOnly(files(voidJar))
    runtimeOnly("net.runelite:injected-client:${project.version}")

    api(libs.rl.http.api)
    api(libs.rl.discord)
    api(libs.rl.awt)
    compileOnly(libs.rl.orange)

    api(libs.slf4j.api)
    api(libs.logback.classic) { exclude("org.slf4j", "slf4j-api") }
    api(libs.jopt)
    api(libs.guava) {
        exclude("com.google.code.findbugs", "jsr305")
        exclude("com.google.errorprone", "error_prone_annotations")
        exclude("com.google.j2objc", "j2objc-annotations")
        exclude("org.codehaus.mojo", "animal-sniffer-annotations")
    }
    api(variantOf(libs.guice.core) { classifier("no_aop") }) {
        exclude("com.google.guava", "guava")
    }
    api(libs.gson)
    api(libs.flatlaf.core)
    implementation(libs.flatlaf.extras)
    api(libs.commons.text)
    api(libs.jna.core)
    api(libs.jna.platform)
    api(libs.findbugs)
    compileOnly(libs.jetbrains.annotations)
    api(libs.protobuf)
    api(libs.lwjgl.core)
    api(libs.lwjgl.opengl)
    api(libs.lwjgl.opencl)

    for (platform in listOf(
        "linux",
        "linux-arm64",
        "macos",
        "macos-arm64",
        "windows-x86",
        "windows",
        "windows-arm64"
    )) {
        runtimeOnly(variantOf(libs.lwjgl.core) { classifier("natives-$platform") })
        runtimeOnly(variantOf(libs.lwjgl.opengl) { classifier("natives-$platform") })
    }

    testImplementation(libs.junit)
    testImplementation(libs.hamcrest)
    testImplementation(libs.mockito)

//    runtimeOnly(files("$buildDir/inject/client.jar"))
}

// make 634 visible to the mixin processor
configurations.annotationProcessor.get().extendsFrom(configurations.compileOnly.get())

tasks.withType<JavaCompile> {
    options.compilerArgs.addAll(listOf("-Aproject=${project.name}", "-parameters"))
    options.encoding = "UTF-8"
    options.release.set(11)
}

val shadowJar = tasks.register<Jar>("shadowJar") {
    dependsOn(configurations.runtimeClasspath)
    manifest { attributes["Main-Class"] = "net.runelite.client.RuneLite" }
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    from(sourceSets.main.get().output)
    from(configurations.runtimeClasspath.map { it.map { if (it.isDirectory) it else zipTree(it) } })
    exclude("META-INF/INDEX.LIST", "META-INF/*.SF", "META-INF/*.DSA", "META-INF/*.RSA", "**/module-info.class")
    archiveClassifier.set("shadow")
}
tasks.assemble { dependsOn(shadowJar) }

publishing {
    publications {
        create<MavenPublication>("runelite-client") {
            from(components["java"])
            artifact(shadowJar) { classifier = "shaded" }
        }
    }
}

// Keep the assemble copy
tasks.named("assemble") {
    doFirst {
        copy {
            from(voidJar)
            into(layout.buildDirectory.dir("inject"))
            rename { "client.jar" }
        }
    }
}

// Keep the disables
tasks.withType<AssembleTask>().configureEach { enabled = false }
tasks.withType<IndexTask>().configureEach { enabled = false }

tasks.withType<JavaExec> {
    // Point to where your 634 DLLs are
    val dllDir = file("$buildDir/inject")
    systemProperty("java.library.path", dllDir.absolutePath)

    // Or copy DLLs there during build
    doFirst {
        copy {
            from("path/to/your/634/dlls") // where jaggl.dll lives
            into(dllDir)
            include("*.dll")
        }
    }
}