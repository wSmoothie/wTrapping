package com.wtrapping.client;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import static org.junit.jupiter.api.Assertions.*;

final class NickHiderTest {
	@Test void onlyTheAccountOrItsLocalEntityCanBeReplaced() {
		UUID account = UUID.randomUUID();
		UUID entity = UUID.randomUUID();
		assertTrue(NickHider.matchesLocal(account, account, entity));
		assertTrue(NickHider.matchesLocal(entity, account, entity));
		assertFalse(NickHider.matchesLocal(UUID.randomUUID(), account, entity));
		assertFalse(NickHider.matchesLocal(null, account, entity));
		assertFalse(NickHider.matchesLocal(entity, account, null));
	}

	@Test void nativePresentationHooksExistAndAreRegistered() throws Exception {
		String generator = Files.readString(Path.of("build.mixin-resources.gradle.kts"));
		for (String hook : java.util.List.of("NickHiderPlayerInfoMixin", "NickHiderPlayerNameMixin", "NickHiderTabNameMixin")) {
			assertTrue(generator.contains('"' + hook + '"'));
		}
		assertMethod("net/minecraft/world/entity/player/Player", "getDisplayName", "()Lnet/minecraft/network/chat/Component;");
		var display = read("net/minecraft/world/entity/player/Player").methods.stream()
			.filter(m -> m.name.equals("getDisplayName")).findFirst().orElseThrow();
		boolean readsName = false;
		for (var instruction : display.instructions) {
			if (instruction instanceof MethodInsnNode call && call.owner.equals("net/minecraft/world/entity/player/Player")
				&& call.name.equals("getName")) readsName = true;
		}
		assertTrue(readsName, "Display-only replacement must preserve vanilla team formatting.");
		assertMethod("net/minecraft/client/gui/components/PlayerTabOverlay", "getNameForDisplay",
			"(Lnet/minecraft/client/multiplayer/PlayerInfo;)Lnet/minecraft/network/chat/Component;");
		var skinHook = read("com/wtrapping/client/mixin/NickHiderPlayerInfoMixin");
		var nativeInfo = read("net/minecraft/client/multiplayer/PlayerInfo");
		for (var method : skinHook.methods) {
			if (!method.name.startsWith("wtrapping$")) continue;
			var inject = method.visibleAnnotations.stream().filter(a -> a.desc.endsWith("/Inject;")).findFirst().orElseThrow();
			int key = inject.values.indexOf("method");
			for (Object target : (java.util.List<?>) inject.values.get(key + 1)) {
				assertTrue(nativeInfo.methods.stream().anyMatch(m -> m.name.equals(target)), target.toString());
			}
		}
	}

	private void assertMethod(String owner, String name, String descriptor) throws Exception {
		assertTrue(read(owner).methods.stream().anyMatch(m -> m.name.equals(name) && m.desc.equals(descriptor)), owner + "." + name);
	}

	private ClassNode read(String name) throws Exception {
		try (InputStream input = getClass().getClassLoader().getResourceAsStream(name + ".class")) {
			assertNotNull(input, name);
			ClassNode node = new ClassNode(Opcodes.ASM9);
			new ClassReader(input).accept(node, 0);
			return node;
		}
	}
}
