plugins {
    java
    id("io.papermc.paperweight.userdev") version "2.0.0-beta.21"
    id("com.gradleup.shadow") version "9.4.3"
}

group = "com.frengor"
val upstream = layout.projectDirectory.dir("..")
val upstreamPom = providers.fileContents(upstream.file("pom.xml")).asText.map { text ->
    Regex("<version>([^<]+)</version>").find(text)!!.groupValues[1]
}
version = upstreamPom.get()

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://nexus.frengor.com/repository/public/") {
        content { includeGroup("com.frengor") }
    }
    maven("https://repo.alessiodp.com/releases/") {
        content { includeGroup("net.byteflux") }
    }
}

dependencies {
    paperweight.paperDevBundle("26.4.1.build.81-alpha")
    implementation("net.byteflux:libby-bukkit:1.3.2")
    implementation("com.frengor:eventmanagerapi:1.0-20220617.013635-12")
    implementation("org.bstats:bstats-bukkit:3.1.0")
    compileOnly("org.xerial:sqlite-jdbc:3.36.0.3")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.mockito:mockito-core:5.23.0")
    testRuntimeOnly("org.junit.vintage:junit-vintage-engine:5.13.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.13.4")
}

java { toolchain.languageVersion.set(JavaLanguageVersion.of(25)) }

sourceSets {
    main {
        java.setSrcDirs(listOf("NMS/Common", "NMS/26_4_R1", "Common", "Commands/Common", "Plugin").map {
            upstream.dir("$it/src/main/java")
        })
        resources.setSrcDirs(listOf(upstream.dir("Plugin/src/main/resources")))
    }
    test {
        java.setSrcDirs(listOf("NMS/Common", "Common", "Commands/Common").map {
            upstream.dir("$it/src/test/java")
        })
    }
}

val generatedTests = layout.buildDirectory.dir("generated/filteredTestSources")
val filterTestSources by tasks.registering(Copy::class) {
    from(upstream.dir("Common/src/test/java-templates"))
    into(generatedTests)
    inputs.property("apiVersion", upstreamPom)
    filter { line -> line.replace("\${project.version}", upstreamPom.get()) }
}
sourceSets.test { java.srcDir(filterTestSources) }

tasks.withType<JavaCompile>().configureEach { options.encoding = "UTF-8" }
tasks.test {
    useJUnitPlatform()
    maxParallelForks = 1
}

tasks.processResources {
    from(upstream) { include("LICENSE", "LGPL", "NOTICE") }
    from(upstream.dir("Common/src/licenses")) { into("META-INF/.libs") }
    from(upstream.dir("Plugin/src/licenses")) { into("META-INF/.libs"); exclude("README.md") }
    filesMatching("plugin.yml") {
        expand("project" to mapOf("version" to project.version, "description" to
            "Custom advancements for Paper 26.4.1", "url" to
            "https://github.com/frengor/UltimateAdvancementAPI"))
        filter { line -> if (line.startsWith("api-version:")) "api-version: '26.4.1'" else line }
    }
}

paperweight.reobfArtifactConfiguration = io.papermc.paperweight.userdev.ReobfArtifactConfiguration.MOJANG_PRODUCTION
tasks.shadowJar {
    archiveBaseName.set("UltimateAdvancementAPI-Plugin")
    archiveClassifier.set("paper-26.4.1")
    manifest.attributes["paperweight-mappings-namespace"] = "mojang"
    relocate("net.byteflux.libby", "com.fren_gor.ultimateAdvancementAPI.libs.net.byteflux.libby")
    relocate("dev.jorel.commandapi", "com.fren_gor.ultimateAdvancementAPI.libs.dev.jorel.commandapi")
    relocate("com.fren_gor.eventManagerAPI", "com.fren_gor.ultimateAdvancementAPI.events")
    relocate("org.bstats", "com.fren_gor.ultimateAdvancementAPI.libs.org.bstats")
    exclude("META-INF/*.SF", "META-INF/*.RSA", "META-INF/*.DSA")
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true
}
tasks.assemble { dependsOn(tasks.shadowJar) }
