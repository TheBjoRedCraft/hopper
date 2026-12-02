import org.gradle.api.tasks.testing.logging.TestExceptionFormat
import org.gradle.api.tasks.testing.logging.TestLogEvent
import xyz.jpenilla.resourcefactory.paper.PaperPluginYaml

plugins {
    java
    id("io.canvasmc.weaver.patcher") version "2.5.4-SNAPSHOT"
    id("xyz.jpenilla.resource-factory-paper-convention") version "1.3.1" apply false
}

paperweight {
    filterPatches = false
    gitFilePatches = true

    upstreams.canvas {
        ref = providers.gradleProperty("canvasCommit")

        patchFile {
            path = "canvas-server/build.gradle.kts"
            outputFile = file("hopper-server/build.gradle.kts")
            patchFile = file("hopper-server/build.gradle.kts.patch")
        }
        patchFile {
            path = "canvas-api/build.gradle.kts"
            outputFile = file("hopper-api/build.gradle.kts")
            patchFile = file("hopper-api/build.gradle.kts.patch")
        }
        patchRepo("paperApi") {
            upstreamPath = "paper-api"
            patchesDir = file("hopper-api/paper-patches")
            outputDir = file("paper-api")
        }
        patchDir("canvasApi") {
            upstreamPath = "canvas-api"
            excludes = listOf("build.gradle.kts", "build.gradle.kts.patch", "paper-patches")
            patchesDir = file("hopper-api/canvas-patches")
            outputDir = file("canvas-api")
        }
    }
}

subprojects {
    apply(plugin = "java-library")

    extensions.configure<JavaPluginExtension> {
        toolchain {
            languageVersion = JavaLanguageVersion.of(25)
        }
    }

    repositories {
        mavenCentral()
        maven("https://repo.papermc.io/repository/maven-public/")
        maven("https://maven.canvasmc.io/public")
    }

    tasks.withType<JavaCompile>().configureEach {
        options.encoding = Charsets.UTF_8.name()
        options.release = 25
        options.isFork = true
        options.compilerArgs.addAll(listOf("-Xlint:-deprecation", "-Xlint:-removal"))
    }
    tasks.withType<ProcessResources>().configureEach {
        filteringCharset = Charsets.UTF_8.name()
    }

    if (project.name.endsWith("test-plugin")) {
        apply(plugin = "xyz.jpenilla.resource-factory-paper-convention")
        dependencies {
            compileOnly(rootProject.projects.hopperServer) {
                targetConfiguration = JavaPlugin.RUNTIME_ELEMENTS_CONFIGURATION_NAME
            }
        }
        extensions.configure<PaperPluginYaml> {
            apiVersion.set(providers.gradleProperty("apiVersion"))
            version = "DEV"
            main = project.findProperty("main")?.toString()?.replace("\"", "")
            foliaSupported = true
            
            tasks.processResources {
                duplicatesStrategy = DuplicatesStrategy.EXCLUDE
            }
        }
    }
}

tasks.register("fixupMinecraftFilePatches") {
    dependsOn(":hopper-server:fixupMinecraftSourcePatches")
}