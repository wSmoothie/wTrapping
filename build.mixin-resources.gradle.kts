import org.gradle.language.jvm.tasks.ProcessResources

val mixinMinecraft = project.name.substringBeforeLast('-').split('.').map(String::toInt)
val mixinLoader = if (project.name == "1.20.1-neoforge") "forge" else project.name.substringAfterLast('-')

fun atLeast(vararg version: Int): Boolean {
    for (index in 0 until maxOf(version.size, mixinMinecraft.size)) {
        val difference = mixinMinecraft.getOrElse(index) { 0 } - version.getOrElse(index) { 0 }
        if (difference != 0) return difference > 0
    }
    return true
}

// Forge's bundled Mixin lags behind its Java version; the level is not the JVM target.
val mixinLevel = when {
    mixinLoader == "forge" && !atLeast(1, 21) -> "JAVA_17"
    mixinLoader == "forge" -> "JAVA_21"
    atLeast(26, 1) -> "JAVA_25"
    atLeast(1, 20, 5) -> "JAVA_21"
    else -> "JAVA_17"
}

val mixins = listOfNotNull(
    "BlockItemInvoker",
    "ClientPacketListenerSignGuiMixin",
    "GuiHiddenPotionEffectsMixin",
    "KeyboardInputToggleSneakMixin",
    "MinecraftToggleSneakUseItemMixin",
    "NickHiderPlayerInfoMixin",
    "NickHiderPlayerNameMixin",
    "NickHiderTabNameMixin",
    "PlayerToggleSneakSecondaryUseMixin",
    // Vanilla restores toggled keys after closing a screen from 1.21.9.
    "ToggleKeyMappingMixin".takeIf { atLeast(1, 21, 9) },
    "VanillaSneakHoldMixin",
    "VanillaSneakOptionMixin"
)

tasks.named<ProcessResources>("processResources") {
    inputs.property("mixins", mixins)
    inputs.property("mixinLevel", mixinLevel)
    inputs.property("modVersion", project.property("mod.version"))
    doLast {
        // WaypointsSupport passes this to wWaypoints.
        destinationDir.resolve("assets/wtrapping/version.txt").writeText(project.property("mod.version").toString())
        destinationDir.resolve("wtrapping.client.mixins.json").writeText("""{
  "required": true,
  "minVersion": "0.8",
  "package": "com.wtrapping.client.mixin",
  "plugin": "com.wtrapping.client.TrappingMixinPlugin",
  "compatibilityLevel": "$mixinLevel",
  "client": [
${mixins.joinToString(",\n") { "    \"$it\"" }}
  ],
  "injectors": {
    "defaultRequire": 1
  }
}
""")
    }
}
