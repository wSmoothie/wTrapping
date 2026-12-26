import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import org.gradle.api.tasks.bundling.AbstractArchiveTask
import org.gradle.language.jvm.tasks.ProcessResources
import java.util.zip.ZipFile

// Fabric remains the source of truth; never maintain a second set of entrypoints/ranges by hand.
fun objectValue(value: Any?): Map<String, Any?> {
    @Suppress("UNCHECKED_CAST")
    return value as? Map<String, Any?> ?: error("Expected metadata object, got $value")
}

fun quiltVersionRange(value: Any?): Any = when (value) {
    is String -> {
        val terms = value.trim().split(Regex("\\s+"))
        if (terms.size == 1) value else mapOf("all" to terms)
    }
    is List<*> -> mapOf("any" to value.map(::quiltVersionRange))
    else -> error("Unsupported Fabric version range: $value")
}

fun quiltDescriptor(fabric: Map<String, Any?>, group: String, loaderVersion: String): Map<String, Any?> {
    val contributors = linkedMapOf<String, String>()
    for ((field, role) in listOf("authors" to "Developer", "contributors" to "Contributor")) {
        for (person in fabric[field] as? List<*> ?: emptyList<Any>()) {
            val name = if (person is String) person else objectValue(person)["name"].toString()
            contributors[name] = role
        }
    }
    val metadata = linkedMapOf<String, Any?>("contributors" to contributors)
    for (key in listOf("name", "description", "license", "icon", "contact")) {
        fabric[key]?.let { metadata[key] = it }
    }
    val dependencies = objectValue(fabric["depends"]).map { (id, range) ->
        mapOf("id" to id, "versions" to quiltVersionRange(range))
    } + mapOf("id" to "quilt_loader", "versions" to ">=$loaderVersion")
    val descriptor = linkedMapOf<String, Any?>(
        "schema_version" to 1,
        "quilt_loader" to linkedMapOf(
            "group" to group,
            "id" to fabric["id"],
            "version" to fabric["version"],
            "metadata" to metadata,
            "intermediate_mappings" to "net.fabricmc:intermediary",
            // Quilt Loader invokes these Fabric interfaces under the same main/client keys.
            // init/client_init instead require QSL's different initializer contracts.
            "entrypoints" to fabric["entrypoints"],
            "depends" to dependencies
        ),
        "minecraft" to mapOf("environment" to fabric["environment"]),
        "mixin" to fabric["mixins"]
    )
    fabric["accessWidener"]?.let { descriptor["access_widener"] = it }
    for ((key, value) in fabric["custom"]?.let(::objectValue).orEmpty()) {
        require(key !in descriptor) { "Custom metadata overrides Quilt field $key" }
        descriptor[key] = value
    }
    // Fabric 'suggests' is advisory. Quilt optional dependencies would enforce its versions.
    return descriptor
}

val quiltMetadataGroup = project.property("mod.group").toString()
val quiltMetadataLoaderVersion = project.property("deps.quilt_loader").toString()

tasks.named<ProcessResources>("processResources") {
    inputs.property("quiltMetadataGroup", quiltMetadataGroup)
    inputs.property("quiltMetadataLoaderVersion", quiltMetadataLoaderVersion)
    doLast {
        val fabric = objectValue(JsonSlurper().parse(destinationDir.resolve("fabric.mod.json")))
        val quilt = quiltDescriptor(fabric, quiltMetadataGroup, quiltMetadataLoaderVersion)
        destinationDir.resolve("quilt.mod.json").writeText(JsonOutput.prettyPrint(JsonOutput.toJson(quilt)) + "\n")
    }
}

// Validate the actual distributable as well as the development jar. This runs for assemble,
// buildAndCollect and publishing, so skipping unit tests cannot silently omit Quilt support.
tasks.withType<AbstractArchiveTask>().configureEach {
    if (name == "jar" || name == "remapJar") {
        doLast {
            ZipFile(archiveFile.get().asFile).use { jar ->
                fun descriptor(name: String): Map<String, Any?> {
                    val entries = jar.entries().asSequence().filter { it.name == name }.toList()
                    check(entries.size == 1) { "${archiveFile.get().asFile.name} must contain exactly one $name" }
                    val text = jar.getInputStream(entries.single()).bufferedReader().use { it.readText() }
                    check(!text.contains("\${")) { "$name contains unexpanded placeholders" }
                    return objectValue(JsonSlurper().parseText(text))
                }
                val fabric = descriptor("fabric.mod.json")
                val quilt = descriptor("quilt.mod.json")
                check(quilt == quiltDescriptor(fabric, quiltMetadataGroup, quiltMetadataLoaderVersion)) {
                    "Quilt metadata drifted from Fabric metadata; regenerate both from processResources"
                }
                val entrypoints = objectValue(fabric["entrypoints"])
                check("client" in entrypoints && "modmenu" in entrypoints)
                check("init" !in entrypoints && "client_init" !in entrypoints) {
                    "Shared Fabric initializer classes must use main/client, not QSL entrypoints"
                }
                for (entries in entrypoints.values) {
                    for (entry in entries as List<*>) {
                        val value = if (entry is String) entry else objectValue(entry)["value"].toString()
                        val path = value.substringBefore("::").replace('.', '/') + ".class"
                        check(jar.getEntry(path) != null) { "Missing initializer class $path" }
                    }
                }
                for (entry in fabric["mixins"] as List<*>) {
                    val path = if (entry is String) entry else objectValue(entry)["config"].toString()
                    check(jar.getEntry(path) != null) { "Missing mixin descriptor $path" }
                }
                for (key in listOf("icon", "accessWidener")) {
                    fabric[key]?.toString()?.let { check(jar.getEntry(it) != null) { "Missing $key resource $it" } }
                }
            }
        }
    }
}

tasks.named("check") { dependsOn(tasks.named("jar")) }
