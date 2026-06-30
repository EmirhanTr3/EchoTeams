plugins {
    kotlin("jvm") version "2.4.0-RC"
    id("com.gradleup.shadow") version "9.4.1"
    id("xyz.jpenilla.run-paper") version "3.0.2"
    id("de.eldoria.plugin-yml.paper") version "0.7.1"
}

group = "cat.emir"
version = "1.0.0"

repositories {
    mavenLocal()
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")
    paperLibrary("org.jetbrains.kotlin:kotlin-stdlib-jdk8")
    implementation("cat.emir:EchoLib:1.0.5")
    paperLibrary("org.spongepowered:configurate-yaml:4.1.2")
    paperLibrary("io.github.classgraph:classgraph:4.8.179")
    paperLibrary("com.h2database:h2:2.3.232")
    paperLibrary("com.zaxxer:HikariCP:7.0.2")
}

tasks {
    runServer {
        minecraftVersion("1.21.11")
        jvmArgs("-Xms2G", "-Xmx2G", "-Dcom.mojang.eula.agree=true")
        systemProperty("stdout.encoding", "UTF-8")
        systemProperty("stderr.encoding", "UTF-8")
    }

    jar.get().enabled = false

    build {
        dependsOn("shadowJar")
    }

    shadowJar {
        archiveClassifier = ""
        relocate("cat.emir.echolib", "cat.emir.echoteams.echolib")
    }
}

paper {
    authors = listOf("EmirhanTr3")
    description = "Adds teams to your server."
    website = "https://github.com/EmirhanTr3/EchoTeams"
    main = "cat.emir.echoteams.EchoTeams"
    loader = "cat.emir.echoteams.load.LibraryLoader"
    apiVersion = "1.21.11"

    // Keep this on!
    generateLibrariesJson = true

    serverDependencies {
    }
}

kotlin {
    jvmToolchain(21)
}