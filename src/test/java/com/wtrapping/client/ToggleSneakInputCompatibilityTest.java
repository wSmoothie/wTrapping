package com.wtrapping.client;

import java.io.InputStream;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;

import static org.junit.jupiter.api.Assertions.*;

/** Native timing contracts: changing the player's query bypasses the previous-input phase. */
final class ToggleSneakInputCompatibilityTest {

	@Test void vanillaCrouchCalculationPrecedesInputRefresh() throws Exception {
		var player = read("net/minecraft/client/player/LocalPlayer");
		var aiStep = player.methods.stream().filter(m -> m.name.equals("aiStep")).findFirst().orElseThrow();
		int query = -1, crouch = -1, refresh = -1;
		for (int i = 0; i < aiStep.instructions.size(); i++) {
			var instruction = aiStep.instructions.get(i);
			if (instruction instanceof MethodInsnNode call) {
				if (call.name.equals("isShiftKeyDown") && query < 0) query = i;
				if (call.name.equals("tick") && call.owner.startsWith("net/minecraft/client/player/") && refresh < 0) refresh = i;
			}
			if (instruction instanceof FieldInsnNode field && field.name.equals("crouching")
				&& field.getOpcode() == Opcodes.PUTFIELD && crouch < 0) crouch = i;
		}
		assertTrue(query >= 0 && query < crouch && crouch < refresh,
			"Review native timing if crouching no longer reads the previous keyboard input");
	}

	@Test void sneakHookTargetsNativeKeyReadAndLeavesPlayerQueryUnmodified() throws Exception {
		var keyboard = read("net/minecraft/client/player/KeyboardInput");
		var tick = keyboard.methods.stream().filter(m -> m.name.equals("tick")).findFirst().orElseThrow();
		boolean shiftRead = false;
		for (var instruction : tick.instructions) {
			if (instruction instanceof FieldInsnNode field && field.name.equals("keyShift")) {
				var next = instruction.getNext();
				while (next != null && next.getOpcode() < 0) next = next.getNext();
				assertInstanceOf(MethodInsnNode.class, next);
				var call = (MethodInsnNode) next;
				assertEquals("net/minecraft/client/KeyMapping", call.owner);
				assertEquals("isDown", call.name);
				assertEquals("()Z", call.desc);
				shiftRead = true;
			}
		}
		assertTrue(shiftRead, "The input hook must intercept vanilla's actual sneak-key read");
		var hook = read("com/wtrapping/client/mixin/KeyboardInputToggleSneakMixin");
		for (var method : hook.methods) {
			for (var instruction : method.instructions) {
				if (instruction instanceof FieldInsnNode field && field.getOpcode() == Opcodes.PUTFIELD) {
					assertFalse(field.name.equals("keyPresses") || field.name.equals("shiftKeyDown"),
					"Input must be constructed by vanilla, not overwritten afterward");
				}
			}
		}
	}

	private ClassNode read(String name) throws Exception {
		try (InputStream input = getClass().getClassLoader().getResourceAsStream(name + ".class")) {
			assertNotNull(input, name);
			ClassNode result = new ClassNode(Opcodes.ASM9);
			new ClassReader(input).accept(result, 0);
			return result;
		}
	}
}
