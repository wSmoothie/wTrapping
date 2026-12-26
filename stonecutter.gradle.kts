plugins {
    id("dev.kikugie.stonecutter")
}

stonecutter active "1.21.11-fabric"

stonecutter parameters {
    val (minecraft, loader) = current.project.split('-', limit = 2)
	val codeLoader = when {
		loader == "quilt" -> "fabric"
		loader == "neoforge" && minecraft == "1.20.1" -> "forge"
		else -> loader
	}

    properties {
		tags(minecraft, loader, codeLoader)
    }

    constants {
		match(codeLoader, "fabric", "neoforge", "forge")
		match(loader, "quilt")
    }

    swaps["mod_version"] = "\"${properties.get<String>("mod.version")}\";"
    swaps["minecraft_version"] = "\"${node.metadata.version}\";"

    replacements {
        string(current.parsed < "1.21.11") {
            replace("Identifier", "ResourceLocation")
            replace("net.minecraft.util.Util", "net.minecraft.Util")
            replace(".identifier()", ".location()")
            replace(".yRot()", ".getYRot()")
            replace(".xRot()", ".getXRot()")
            replace("net.minecraft.client.renderer.rendertype.RenderType", "net.minecraft.client.renderer.RenderType")
        }

		string(current.parsed < "1.21.9") {
			replace("net.minecraft.world.entity.player.PlayerSkin", "net.minecraft.client.resources.PlayerSkin")
			replace("com.mojang.blaze3d.font.UnbakedGlyph", "com.mojang.blaze3d.font.GlyphInfo")
			replace("UnbakedGlyph", "GlyphInfo")
			replace("glyph.info().getAdvance()", "glyph.getAdvance()")
			replace(".getProfile().name()", ".getProfile().getName()")
			replace(".getWindow().handle()", ".getWindow().getWindow()")
			replace("InputConstants.isKeyDown(client.getWindow(),", "InputConstants.isKeyDown(client.getWindow().getWindow(),")
			replace("InputConstants.isKeyDown(window,", "InputConstants.isKeyDown(window.getWindow(),")
		}

        string(current.parsed >= "26.1") {
            replace("KeyBindingHelper", "KeyMappingHelper")
            replace("client.keybinding.v1", "client.keymapping.v1")
            replace("registerKeyBinding", "registerKeyMapping")
            replace("net.minecraft.client.gui.render.state", "net.minecraft.client.renderer.state.gui")
			replace("com.mojang.blaze3d.platform.DepthTestFunction", "com.mojang.blaze3d.platform.CompareOp")
			replace("DepthTestFunction", "CompareOp")
			replace("DepthTestFunction.NO_DEPTH_TEST", "CompareOp.ALWAYS_PASS")
			replace("DepthTestFunction.LEQUAL_DEPTH_TEST", "CompareOp.LESS_THAN_OR_EQUAL")
			replace("net.fabricmc.fabric.api.client.rendering.v1.world.", "net.fabricmc.fabric.api.client.rendering.v1.level.")
			replace("net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext", "net.fabricmc.fabric.api.client.rendering.v1.level." + if (current.parsed >= "26.4") "LevelSubmitContext" else "LevelRenderContext")
			replace("WorldRenderContext", if (current.parsed >= "26.4") "LevelSubmitContext" else "LevelRenderContext")
			replace("WorldRenderEvents", "LevelRenderEvents")
			replace("context.matrices()", "context.poseStack()")
			replace("context.consumers()", "context.bufferSource()")
			replace("context.commandQueue()", "context.submitNodeCollector()")
        }

		// Keep extractor adapters in our namespace on every loader to avoid collisions with other mods.
		string(current.parsed >= "26.1") {
			replace("import net.minecraft.client.gui.GuiGraphics;", "import com.wwaypoints.client.compat.GuiGraphics26;")
			replace("net.minecraft.client.gui.GuiGraphics graphics", "com.wwaypoints.client.compat.GuiGraphics26 graphics")
			replace("net.minecraft.client.gui.GuiGraphics guiGraphics", "com.wwaypoints.client.compat.GuiGraphics26 guiGraphics")
			replace("GuiGraphics ", "GuiGraphics26 ")
			replace("new GuiGraphics(", "new GuiGraphics26(")
			replace("import net.minecraft.client.gui.components.PlayerFaceRenderer;", "import com.wwaypoints.client.compat.PlayerFaceRenderer26;")
			replace("PlayerFaceRenderer.", "PlayerFaceRenderer26.")
		}

		string(current.parsed < "1.21.9" && (current.project.endsWith("-neoforge") || current.project.endsWith("-forge"))) {
			replace("net.minecraft.client.input.KeyEvent", "com.wwaypoints.client.compat.KeyEvent")
			replace("net.minecraft.client.input.CharacterEvent", "com.wwaypoints.client.compat.CharacterEvent")
			replace("net.minecraft.client.input.MouseButtonEvent", "com.wwaypoints.client.compat.MouseButtonEvent")
		}

		string(current.parsed >= "26.2") {
			replace("com.mojang.blaze3d.vertex.VertexFormat.Mode", "com.mojang.blaze3d.PrimitiveTopology")
			replace("VertexFormat.Mode", "PrimitiveTopology")
			replace(".setScreen(", ".setScreenAndShow(")
			replace(".gui.getChat()", ".gui.hud.getChat()")
			replace(".gui.setOverlayMessage(", ".gui.hud.setOverlayMessage(")
			replace(".gameRenderer.getMainCamera()", ".gameRenderer.mainCamera()")
			replace("client.getToastManager()", "client.gui.toastManager()")
		}

		string(current.parsed >= "26.3") {
			replace("org.lwjgl.glfw.GLFW", "com.wwaypoints.client.compat.GLFW26")
			replace("GLFW.", "GLFW26.")
			replace("InputConstants.Type.KEYSYM", "InputConstants.Type.KEYBOARD")
			replace("InputConstants.isKeyDown(client.getWindow(),", "InputConstants.isKeyDown(")
			replace("event.button()", "com.wwaypoints.client.compat.SdlInputCompat.legacyMouseButton(event)")
			replace("e.button()", "com.wwaypoints.client.compat.SdlInputCompat.legacyMouseButton(e)")
			replace("scaled.button()", "com.wwaypoints.client.compat.SdlInputCompat.legacyMouseButton(scaled)")
			replace("InputConstants.Type.MOUSE.getOrCreate(", "com.wwaypoints.client.compat.SdlInputCompat.mouseKey(")
			replace("Util.getPlatform().openUri", "com.mojang.blaze3d.Blaze3D.openUri")
			replace("Util.getPlatform().openPath", "com.mojang.blaze3d.Blaze3D.openPath")
			replace("InteractionResult.SwingSource.CLIENT", "InteractionResult.SwingSource.PREDICTED")
			replace("com.mojang.blaze3d.pipeline.ColorTargetState", "com.mojang.renderpearl.api.pipeline.ColorTargetState")
			replace("com.mojang.blaze3d.pipeline.DepthStencilState", "com.mojang.renderpearl.api.pipeline.DepthStencilState")
			replace("com.mojang.blaze3d.pipeline.BlendFunction", "com.mojang.renderpearl.api.pipeline.BlendFunction")
			replace("com.mojang.blaze3d.platform.CompareOp", "com.mojang.renderpearl.api.pipeline.CompareOp")
			replace("com.mojang.blaze3d.shaders.UniformType", "com.mojang.renderpearl.api.pipeline.UniformType")
			replace("com.mojang.blaze3d.PrimitiveTopology", "com.mojang.renderpearl.api.pipeline.PrimitiveTopology")
			replace("com.mojang.blaze3d.buffers.GpuBuffer", "com.mojang.renderpearl.api.buffers.GpuBuffer")
			replace("com.mojang.blaze3d.textures.Gpu", "com.mojang.renderpearl.api.textures.Gpu")
			replace("com.mojang.blaze3d.systems.CommandEncoder", "com.mojang.renderpearl.api.commands.CommandEncoder")
			replace("com.mojang.blaze3d.systems.RenderPass", "com.mojang.renderpearl.api.commands.RenderPass")
			replace("com/mojang/blaze3d/textures/GpuTexture", "com/mojang/renderpearl/api/textures/GpuTexture")
			replace("com/mojang/blaze3d/systems/CommandEncoder", "com/mojang/renderpearl/api/commands/CommandEncoder")
		}
		string(current.parsed >= "26.3" && current.parsed < "26.4") {
			replace("com.mojang.blaze3d.pipeline.RenderPipeline", "com.mojang.renderpearl.api.pipeline.RenderPipeline")
			replace("com.mojang.blaze3d.vertex.VertexFormat", "com.mojang.renderpearl.api.vertex.VertexFormat")
			replace("com/mojang/blaze3d/pipeline/RenderPipeline", "com/mojang/renderpearl/api/pipeline/RenderPipeline")
		}
		string(current.parsed >= "26.4") {
			replace("net.minecraft.util.Mth.clamp(", "java.lang.Math.clamp(")
			replace("Mth.clamp(", "Math.clamp(")
			replace("net.minecraft.commands.SharedSuggestionProvider", "net.minecraft.commands.suggestions.SuggestionContext")
			replace("SharedSuggestionProvider", "SuggestionContext")

			replace("net.minecraft.client.renderer.RenderPipelines", "net.minecraft.client.gui.GuiPipeline")
			replace("RenderPipelines.GUI_TEXTURED", "GuiPipeline.TEXTURED")
			replace("net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED", "net.minecraft.client.gui.GuiPipeline.TEXTURED")
			replace("fluid.is(Fluids.WATER) || fluid.is(Fluids.FLOWING_WATER)", "fluid.is(Fluids.WATER)")
			replace("fluid.is(Fluids.LAVA) || fluid.is(Fluids.FLOWING_LAVA)", "fluid.is(Fluids.LAVA)")
			replace("blit(RenderPipeline pipeline,", "blit(net.minecraft.client.gui.GuiPipeline pipeline,")
			replace("RenderSetup.builder(pipeline)", "RenderSetup.nonOitBuilder(pipeline)")
			replace("isHoveredOrFocused()", "isHighlighted()")
		}
    }
}

val fabricReleaseAnchors = listOf(
	"1.20", "1.20.2", "1.20.3", "1.20.5",
	"1.21", "1.21.2", "1.21.4", "1.21.5", "1.21.6", "1.21.9", "1.21.11",
	"26.1", "26.2", "26.3", "26.4", "26.4.1"
)
val neoForgeReleaseAnchors = listOf("1.20.1") + fabricReleaseAnchors.filterNot { it == "1.20" }
    .flatMap { if (it == "1.20.3") listOf(it, "1.20.4") else listOf(it) }
val forgeVersions = listOf("1.20", "1.20.1", "1.20.2", "1.20.3", "1.20.4", "1.20.6", "1.21", "1.21.1", "1.21.3", "1.21.4", "1.21.5", "1.21.6", "1.21.7", "1.21.8", "1.21.9", "1.21.10", "1.21.11", "26.1", "26.2", "26.3", "26.4", "26.4.1")

tasks.register<Delete>("cleanCohorts") {
	group = "build"
	description = "Deletes collected compatibility-cohort jars."
	delete(layout.buildDirectory.dir("cohorts"))
}

tasks.register<Delete>("cleanVersionBuilds") {
	group = "build"
	description = "Deletes generated build outputs under versions without touching collected cohort jars."
	delete(provider {
		layout.projectDirectory.dir("versions").asFile.listFiles()
			?.filter { it.isDirectory }
			?.map { it.resolve("build") }
			.orEmpty()
	})
}

tasks.register("buildCohorts") {
	group = "build"
	description = "Builds and collects Fabric+Quilt, NeoForge, and native Forge jars."
	dependsOn(fabricReleaseAnchors.map { ":${it}-fabric:buildAndCollect" })
	dependsOn(neoForgeReleaseAnchors.map { ":${it}-neoforge:buildAndCollect" })
	dependsOn(forgeVersions.map { ":${it}-forge:buildAndCollect" })
}
