plugins {
    java
    id("net.neoforged.moddev") version "2.0.148"
}

group = "com.msdoggirl.mekvamp"
version = "1.21.1-${property("modVersion")}"
base.archivesName.set("mekvamp")
layout.buildDirectory.set(layout.projectDirectory.dir("build/neoforge-1.21.1"))
java.toolchain.languageVersion.set(JavaLanguageVersion.of(21))

neoForge {
    version = "21.1.267"
    runs {
        create("client") { client() }
        create("server") { server(); programArgument("--nogui") }
    }
    mods { create("mekvamp") { sourceSet(sourceSets.main.get()) } }
}

repositories {
    exclusiveContent {
        forRepository { maven("https://api.modrinth.com/maven") }
        filter { includeGroup("maven.modrinth") }
    }
}

dependencies {
    implementation("maven.modrinth:mekanism:5KzzycBT")
    implementation("maven.modrinth:vampirism:8KCSZKt6")
    runtimeOnly("maven.modrinth:jei:iv3KiVkE") // JEI 19.64.0.455 for NeoForge 1.21.1
}

tasks.processResources {
    val modVersion = project.property("modVersion")
    inputs.property("modVersion", modVersion)
    filesMatching("META-INF/neoforge.mods.toml") { expand(mapOf("modVersion" to modVersion)) }
}
