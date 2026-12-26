package com.wtrapping.client;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;

import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class ToggleSneakUseItemMixinCompatibilityTest {
	@Test
	void useItemHooksMatchTheNativeCallsWithoutUnavailableInjectorTypes() throws Exception {
		ClassNode hook = read("com/wtrapping/client/mixin/MinecraftToggleSneakUseItemMixin");
		ClassNode minecraft = read("net/minecraft/client/Minecraft");
		assertNotNull(hook);
		assertNotNull(minecraft);

		int redirects = 0;
		int wraps = 0;
		int matchedTargets = 0;
		for (var method : hook.methods) {
			if (method.visibleAnnotations == null) continue;
			for (AnnotationNode annotation : method.visibleAnnotations) {
				boolean redirect = annotation.desc.endsWith("/Redirect;");
				boolean wrap = annotation.desc.endsWith("/WrapOperation;");
				if (!redirect && !wrap) continue;
				if (redirect) redirects++;
				if (wrap) wraps++;
				AnnotationNode at = annotationValue(value(annotation, "at"));
				String target = (String)value(at, "target");
				boolean matched = minecraft.methods.stream()
					.filter(nativeMethod -> nativeMethod.name.equals("startUseItem"))
					.flatMap(nativeMethod -> nativeMethod.instructions.iterator().hasNext()
						? java.util.stream.StreamSupport.stream(
							java.util.Spliterators.spliteratorUnknownSize(nativeMethod.instructions.iterator(), 0), false)
						: java.util.stream.Stream.empty())
					.anyMatch(instruction -> instruction instanceof MethodInsnNode call
						&& target.equals("L" + call.owner + ";" + call.name + call.desc));
				assertTrue(matched, "Use-item hook misses native invocation: " + target);
				matchedTargets++;
			}
		}

		assertEquals(2, matchedTargets);
		//? if forge && <1.21.11 {
		/*assertEquals(2, redirects, "Forge 47/52 must use core Mixin redirects");
		assertEquals(0, wraps, "Forge 47/52 do not provide MixinExtras at runtime");
		assertTrue(hook.methods.stream().noneMatch(method -> method.desc.contains("llamalad7/mixinextras")));
		*///?} else {
		assertEquals(0, redirects);
		assertEquals(2, wraps, "Loaders with MixinExtras retain composable operation wrappers");
		//?}
	}

	private static Object value(AnnotationNode annotation, String name) {
		return annotation.values.get(annotation.values.indexOf(name) + 1);
	}

	private static AnnotationNode annotationValue(Object value) {
		if (value instanceof AnnotationNode annotation) return annotation;
		if (value instanceof java.util.List<?> values && values.size() == 1 && values.get(0) instanceof AnnotationNode annotation) {
			return annotation;
		}
		throw new IllegalArgumentException("Expected one nested annotation, got " + value);
	}

	private ClassNode read(String name) throws Exception {
		try (InputStream input = getClass().getClassLoader().getResourceAsStream(name + ".class")) {
			if (input == null) return null;
			ClassNode node = new ClassNode(Opcodes.ASM9);
			new ClassReader(input).accept(node, 0);
			return node;
		}
	}
}
