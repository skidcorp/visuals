import org.jetbrains.kotlin.gradle.dsl.JvmTarget

val modName = project.property("mod_name") as String
val modId = project.property("mod_id") as String
val modVersion = project.property("mod_version") as String
val modDescription = project.property("mod_description") as String
val baseGroup = project.property("base_group") as String

val javaVersion = project.property("java_version") as String
val minecraftVersion = project.property("minecraft_version") as String
val fabricLoaderVersion = project.property("fabric_loader_version") as String
val oslVersion = project.property("osl_version") as String

val oneconfigVersion = project.property("oneconfig_version") as String
val modMenuVersion = project.property("mod_menu_version") as String

repositories {
    mavenCentral()
    google()

    exclusiveContent {
        forRepository { mavenCentral() }
        filter { includeModule("org.lwjgl", "lwjgl-stb") }
    }

    maven("https://maven.cloverclient.com/releases")
    maven("https://repo.polyfrost.org/releases")
}

// Ploceus gets the MCP mappings from Forge's Maven, which often times out, so ask it for nothing else.
repositories.withType<MavenArtifactRepository>().configureEach {
    if (url.host == "maven.minecraftforge.net") content { includeGroupByRegex("de\\.oceanlabs.*") }
}

plugins {
    id("net.fabricmc.fabric-loom-remap") version "1.19-SNAPSHOT"
    id("ploceus") version "1.19-SNAPSHOT"
    id("org.jetbrains.kotlin.jvm") version "2.4.21"
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.21"
    id("dev.deftu.gradle.bloom") version "0.2.0"
}

ploceus {
    setIntermediaryGeneration(2)
}

base {
    archivesName.set("$modId-$modVersion-${minecraftVersion}_ornithe")
}

// A tiny extra mod that loads a world, turns every effect on and takes screenshots. Never shipped.
val smoke: SourceSet by sourceSets.creating {
    compileClasspath += sourceSets.main.get().output + sourceSets.main.get().compileClasspath
    runtimeClasspath += sourceSets.main.get().output + sourceSets.main.get().runtimeClasspath
}

loom {
    runConfigs.remove(runConfigs["server"])
    runs.create("smoke") {
        client()
        name("Smoke Test")
        source(smoke)
        runDir("build/smoke-run")
    }
}

dependencies {
    minecraft("com.mojang:minecraft:$minecraftVersion")
    mappings(ploceus.mcpMappings("stable", "1.8.9", "22"))
    modImplementation("net.fabricmc:fabric-loader:$fabricLoaderVersion")
    ploceus.dependOsl(oslVersion)

    modImplementation("org.polyfrost.oneconfig:$minecraftVersion-ornithe:$oneconfigVersion")
    modImplementation("com.terraformersmc:modmenu:$modMenuVersion+mc$minecraftVersion")

    testImplementation(kotlin("test"))
}

tasks.named("runSmoke") {
    // In development OSL is only there as separate modules, without the "osl" mod
    val overrides = layout.buildDirectory.file("smoke-run/config/fabric_loader_dependencies.json").get().asFile
    doFirst {
        overrides.parentFile.mkdirs()
        overrides.writeText("""{"version":1,"overrides":{"$modId":{"-depends":{"osl":""}}}}""")
    }
}

bloom {
    replacement("@MOD_VERSION@", modVersion)
}

tasks.processResources {
    val props = mapOf(
        "mod_id" to modId,
        "mod_name" to modName,
        "mod_version" to modVersion,
        "mod_description" to modDescription,
        "base_group" to baseGroup,

        "java_version" to javaVersion,
        "minecraft_version" to minecraftVersion,
        "fabric_loader_version" to fabricLoaderVersion,
        "osl_version" to oslVersion,

        "oneconfig_version" to oneconfigVersion,
        "mod_menu_version" to modMenuVersion,
    )

    inputs.properties(props)

    filesMatching(listOf("fabric.mod.json", "mixins.*.json")) {
        expand(props)
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release = javaVersion.toInt()
}

java {
    withSourcesJar()
    sourceCompatibility = JavaVersion.toVersion(javaVersion)
    targetCompatibility = JavaVersion.toVersion(javaVersion)

    toolchain {
        languageVersion.set(JavaLanguageVersion.of(javaVersion))
    }
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.fromTarget(javaVersion)
    }
}

tasks.test {
    useJUnitPlatform()
}

tasks.jar {
    inputs.property("archivesName", base.archivesName)

    from("LICENSE") {
        rename { "${it}_${base.archivesName.get()}" }
    }
}
