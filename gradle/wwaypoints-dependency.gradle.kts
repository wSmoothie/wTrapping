// wTrapping compiles against a matching wWaypoints jar from a local checkout.
// Default checkout: ../wWaypoints. Override it with -Pwtrapping.waypointsRoot=<path>.
// Without a checkout, pass the released jar for one target with -Pwtrapping.waypointsJar=<file>.
apply(from = rootProject.file("gradle/compatibility-cohorts.gradle.kts"))

val minecraftVersion = project.name.substringBeforeLast('-')
val loader = project.name.substringAfterLast('-')
val cohortLabel = extra["compatibility.cohortLabel"] as String
val cohortAnchor = extra["compatibility.anchorVersion"] as String

// Each Forge version before 26.1 has its own wWaypoints jar. Every other jar covers a range of Minecraft versions.
val ownJar = project.name == "1.20.1-neoforge" || loader == "forge" && !minecraftVersion.startsWith("26.")
val target = if (ownJar) project.name else "$cohortAnchor-${if (loader == "quilt") "fabric" else loader}"
val loaderName = mapOf("fabric" to "Fabric", "quilt" to "Fabric", "forge" to "Forge", "neoforge" to "NeoForge").getValue(loader)
val root = rootProject.file(rootProject.findProperty("wtrapping.waypointsRoot") ?: "../wWaypoints")
val waypointsVersion by lazy {
    root.resolve("stonecutter.properties.toml").readLines().first { it.startsWith("mod.version") }.substringAfter('"').substringBefore('"')
}
val releasedJar = rootProject.findProperty("wtrapping.waypointsJar")
val jar = if (releasedJar != null) rootProject.file(releasedJar) else root.resolve("versions/$target/build/libs/wWaypoints $waypointsVersion $loaderName ${if (ownJar) minecraftVersion else cohortLabel}.jar")

// Loom reads mod dependencies while configuring, so a missing jar would otherwise fail with an unrelated error.
if (!jar.exists()) {
    throw GradleException("Missing wWaypoints jar for ${project.name}: $jar\n" +
        "Build it in $root with: ./gradlew -Pwwaypoints.targets=$target :$target:build")
}
extra["wwaypoints.jar"] = jar
