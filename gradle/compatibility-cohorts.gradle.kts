data class MinecraftCompatibilityCohort(
    val label: String,
    val anchor: String,
    val members: List<String>
) {
    init {
        require(members.isNotEmpty()) { "A compatibility cohort cannot be empty." }
        require(anchor == members.first()) { "Cohort ${label} must use its oldest member as the anchor." }
    }

    fun loaderRange(loader: String): String {
        if (members.size == 1) return members.single()
        return if (loader == "neoforge" || loader == "forge") {
            "${members.first()},${members.last()}"
        } else {
            ">=${members.first()} <=${members.last()}"
        }
    }
}

val compatibilityCohorts = listOf(
    MinecraftCompatibilityCohort("1.20-1.20.1", "1.20", listOf("1.20", "1.20.1")),
    MinecraftCompatibilityCohort("1.20.2", "1.20.2", listOf("1.20.2")),
    MinecraftCompatibilityCohort("1.20.3-4", "1.20.3", listOf("1.20.3", "1.20.4")),
    MinecraftCompatibilityCohort("1.20.5-6", "1.20.5", listOf("1.20.5", "1.20.6")),
    MinecraftCompatibilityCohort("1.21-1.21.1", "1.21", listOf("1.21", "1.21.1")),
    MinecraftCompatibilityCohort("1.21.2-3", "1.21.2", listOf("1.21.2", "1.21.3")),
    MinecraftCompatibilityCohort("1.21.4", "1.21.4", listOf("1.21.4")),
    MinecraftCompatibilityCohort("1.21.5", "1.21.5", listOf("1.21.5")),
    MinecraftCompatibilityCohort("1.21.6-8", "1.21.6", listOf("1.21.6", "1.21.7", "1.21.8")),
    MinecraftCompatibilityCohort("1.21.9-10", "1.21.9", listOf("1.21.9", "1.21.10")),
    MinecraftCompatibilityCohort("1.21.11", "1.21.11", listOf("1.21.11")),
    MinecraftCompatibilityCohort("26.1-26.1.2", "26.1", listOf("26.1", "26.1.1", "26.1.2")),
    MinecraftCompatibilityCohort("26.2", "26.2", listOf("26.2")),
    MinecraftCompatibilityCohort("26.3", "26.3", listOf("26.3")),
    MinecraftCompatibilityCohort("26.4", "26.4", listOf("26.4")),
    MinecraftCompatibilityCohort("26.4.1", "26.4.1", listOf("26.4.1"))
)

val compatibilityLoader = project.name.substringAfterLast('-')
val compatibilityMinecraft = project.name.removeSuffix("-${compatibilityLoader}")
// NeoForge 1.20.4 changed networking APIs; the 1.20.3 binary cannot cover both.
val compatibilityCohort = if (compatibilityLoader == "neoforge" &&
    compatibilityMinecraft in listOf("1.20.3", "1.20.4")) {
    MinecraftCompatibilityCohort(compatibilityMinecraft, compatibilityMinecraft, listOf(compatibilityMinecraft))
} else {
    compatibilityCohorts.singleOrNull { compatibilityMinecraft in it.members }
        ?: error("No compatibility cohort contains Minecraft ${compatibilityMinecraft}")
}
val compatibilityAnchor = compatibilityMinecraft == compatibilityCohort.anchor

extra["compatibility.minecraftRange"] = if (compatibilityAnchor) {
    compatibilityCohort.loaderRange(compatibilityLoader)
} else {
    compatibilityMinecraft
}
extra["compatibility.archiveVersion"] = if (compatibilityAnchor) {
    compatibilityCohort.label
} else {
    compatibilityMinecraft
}
extra["compatibility.releaseAnchor"] = compatibilityAnchor && compatibilityLoader != "quilt"
extra["compatibility.cohortLabel"] = compatibilityCohort.label
extra["compatibility.anchorVersion"] = compatibilityCohort.anchor
extra["compatibility.cohortMembers"] = compatibilityCohort.members.joinToString(",")
