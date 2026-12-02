plugins {
    kotlin("jvm") version "2.4.20"
    id("de.eldoria.plugin-yml.paper") version "0.9.0"
    id("com.gradleup.shadow") version "9.2.2"
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    compileOnly(projects.hopperApi)

    implementation(kotlin("stdlib"))
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
    implementation("com.github.shynixn.mccoroutine:mccoroutine-folia-api:2.23.0")
    implementation("com.github.shynixn.mccoroutine:mccoroutine-folia-core:2.23.0")
}

kotlin {
    jvmToolchain(25)
}

paper {
    main = findProperty("main") as String
    apiVersion = "26.3"
    foliaSupported = true

    authors = listOf("TheBjoRedCraft")
}