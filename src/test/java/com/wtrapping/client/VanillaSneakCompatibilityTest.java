package com.wtrapping.client;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import static org.junit.jupiter.api.Assertions.*;

final class VanillaSneakCompatibilityTest {
    @Test void restoreHookMatchesTheNativeToggleStateContract() throws Exception {
        var mapping = read("net/minecraft/client/ToggleKeyMapping");
        boolean restoreState = mapping.fields.stream().anyMatch(field -> field.name.equals("releasedByScreenWhenDown"))
            && mapping.fields.stream().anyMatch(field -> field.name.equals("shouldRestore"))
            && mapping.methods.stream().anyMatch(method -> method.name.equals("shouldRestoreStateOnScreenClosed")
                && method.desc.equals("()Z"));
        try (var input = getClass().getClassLoader().getResourceAsStream("wtrapping.client.mixins.json")) {
            assertNotNull(input);
            var descriptor = com.google.gson.JsonParser.parseReader(new InputStreamReader(input, StandardCharsets.UTF_8))
                .getAsJsonObject();
            boolean registered = java.util.stream.StreamSupport.stream(descriptor.getAsJsonArray("client").spliterator(), false)
                .anyMatch(name -> name.getAsString().equals("ToggleKeyMappingMixin"));
            assertEquals(restoreState, registered, "Register screen-close restoration wherever vanilla provides its state");
        }
    }

    @Test void nativeOptionFactoryAndToggleSupplierMatchTheHooks() throws Exception {
        // Vanilla changed this parameter in 26.2; VanillaSneakOptionMixin names the descriptor as a
        // string, so if this stops matching the injection fails when Mixin applies, at launch.
        //? if <26.2
        String onChange = "Ljava/util/function/Consumer;";
        //? if >=26.2
        //String onChange = "Lnet/minecraft/client/OptionInstance$ValueUpdateListener;";
        var option = read("net/minecraft/client/OptionInstance");
        assertTrue(option.methods.stream().anyMatch(method -> method.name.equals("createButton")
            && method.desc.equals("(Lnet/minecraft/client/Options;III" + onChange
                + ")Lnet/minecraft/client/gui/components/AbstractWidget;")),
            "VanillaSneakOptionMixin's createButton target must exist on this version");
        var mapping = read("net/minecraft/client/ToggleKeyMapping");
        var setDown = mapping.methods.stream().filter(method -> method.name.equals("setDown") && method.desc.equals("(Z)V"))
            .findFirst().orElseThrow();
        boolean supplierRead = false;
        for (var instruction : setDown.instructions) {
            if (instruction instanceof MethodInsnNode call && call.owner.equals("java/util/function/BooleanSupplier")
                && call.name.equals("getAsBoolean")) supplierRead = true;
        }
        assertTrue(supplierRead, "Hold behavior must replace the native mode decision, not a saved option.");
    }

    @Test void nativeModeHooksAreRegisteredAndDoNotWritePlayerPreferences() throws Exception {
        String generator = Files.readString(Path.of("build.mixin-resources.gradle.kts"));
        for (String name : java.util.List.of("VanillaSneakOptionMixin", "VanillaSneakHoldMixin")) {
            assertTrue(generator.contains('"' + name + '"'));
            for (var method : read("com/wtrapping/client/mixin/" + name).methods) {
                for (var instruction : method.instructions) {
                    if (instruction instanceof MethodInsnNode call) {
                        assertFalse(call.owner.equals("net/minecraft/client/Options") && call.name.equals("save"));
                        assertFalse(call.owner.equals("net/minecraft/client/OptionInstance") && call.name.equals("set"));
                    }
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
