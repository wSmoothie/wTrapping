import net.minecraftforge.gradle.ForgeGradleExtension
import net.minecraftforge.gradle.MinecraftExtensionForProject
import org.gradle.api.tasks.bundling.AbstractArchiveTask

plugins {
    java
    id("net.minecraftforge.gradle")
    `maven-publish`
}

apply(from = rootProject.file("build.mixin-resources.gradle.kts"))
apply(from = rootProject.file("gradle/wwaypoints-dependency.gradle.kts"))
apply(from = rootProject.file("gradle/resource-pack-metadata.gradle.kts"))

version = "${property("mod.version")}+mc${sc.current.version}"
group = property("mod.group") as String
base.archivesName = "${property("mod.name")} ${property("mod.version")} Forge ${sc.current.version}"

val clientSourceSet = sourceSets.create("client")
sourceSets.main {
    java.source(clientSourceSet.java)
    resources.source(clientSourceSet.resources)
    // Forge scans one directory for both mods.toml and its annotated entrypoint.
    // Match the MDKs' merge-source-sets output layout for ForgeGradle targets.
    val mergedOutput = layout.buildDirectory.dir("sourceSets/main")
    output.setResourcesDir(mergedOutput)
    java.destinationDirectory.set(mergedOutput)
}

// Source recompilation avoids the broken joined-binary mappings/patches on these targets.
val forgeMinecraft = extensions.getByType<MinecraftExtensionForProject>()
val forgeGradle = extensions.getByType<ForgeGradleExtension>()
forgeMinecraft.mappings("official", sc.current.version)
forgeMinecraft.runs.register("client") {
    workingDir.set(rootProject.layout.projectDirectory.dir("run/${sc.current.project}"))
    args("--mixin", "wtrapping.client.mixins.json")
}

// Directory-based development runs need the explicit argument above; installed
// jars are discovered by Forge through their manifest instead of TOML mixins.
tasks.jar {
    manifest.attributes("MixinConfigs" to "wtrapping.client.mixins.json")
}

repositories {
    forgeMinecraft.mavenizer(this)
    maven(forgeGradle.forgeMaven)
    maven(forgeGradle.minecraftLibsMaven)
    maven("https://maven.fabricmc.net/")
    mavenCentral()
}

val waypointsJar = extra["wwaypoints.jar"] as File

dependencies {
    compileOnly(files(waypointsJar))
    runtimeOnly(files(waypointsJar))
    implementation(forgeMinecraft.dependency("net.minecraftforge:forge:${sc.current.version}-${property("deps.forge")}"))
    compileOnly("net.fabricmc:fabric-loader:0.18.2")
    compileOnly("io.github.llamalad7:mixinextras-common:0.5.4")
    if (sc.current.parsed >= "1.21.11") {
        annotationProcessor("net.minecraftforge:eventbus-validator:7.0.5")
    }

}

java {
    withSourcesJar()
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
    toolchain.languageVersion = JavaLanguageVersion.of(21)
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release = 21
}

tasks.withType<AbstractArchiveTask>().configureEach { archiveVersion.set("") }
tasks.named("compileJava") { dependsOn(tasks.named("stonecutterGenerateClient")) }
tasks.named("processResources") { dependsOn(tasks.named("stonecutterGenerateClient")) }
apply(from = rootProject.file("gradle/native-unit-tests.gradle.kts"))

tasks.processResources {
    exclude("fabric.mod.json", "quilt.mod.json", "META-INF/neoforge.mods.toml")
    val props = mapOf(
        "version" to project.property("mod.version"),
        "minecraft_version" to sc.current.version,
        "javafml_version" to (project.property("deps.forge") as String).substringBefore('.'),
        "forge_version" to project.property("deps.forge")
    )
    inputs.properties(props)
    filesMatching("META-INF/mods.toml") { expand(props) }
}

// These Forge targets use official names at runtime, so the standard jar is the
// distribution artifact. ForgeGradle does not provide Loom's remapJar task.
tasks.register<Copy>("buildAndCollect") {
    group = "build"
    description = "Builds this native Forge jar and collects it at the repository root."
    dependsOn(tasks.jar)
    from(tasks.jar)
    into(rootProject.layout.buildDirectory.dir("cohorts"))
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            artifactId = property("mod.name") as String
            artifact(tasks.jar)
        }
    }
}
