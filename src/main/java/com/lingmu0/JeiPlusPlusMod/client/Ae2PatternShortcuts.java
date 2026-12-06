package com.lingmu0.JeiPlusPlusMod.client;

import com.lingmu0.JeiPlusPlusMod.JeiPlusPlusConfig;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.lwjgl.glfw.GLFW;

/** Shortcuts held while clicking AE2's Encode button. */
public final class Ae2PatternShortcuts {
    enum Mode { NONE, MISSING, ALL }

    private Ae2PatternShortcuts() {
    }

    static Mode pressedMode() {
        InputConstants.Key all = parseKey(JeiPlusPlusConfig.AE2_BATCH_ENCODE_ALL_KEY.get());
        if (isDown(all, GLFW.GLFW_KEY_LEFT_CONTROL)) return Mode.ALL;
        InputConstants.Key missing = parseKey(JeiPlusPlusConfig.AE2_BATCH_ENCODE_MISSING_KEY.get());
        return isDown(missing, GLFW.GLFW_KEY_LEFT_SHIFT) ? Mode.MISSING : Mode.NONE;
    }

    public static Component encodeTooltip(Component original) {
        MutableComponent tooltip = original.copy();
        appendHint(tooltip, JeiPlusPlusConfig.AE2_BATCH_ENCODE_MISSING_KEY.get(),
            "jei_plus_plus.ae2.batch_missing_hint");
        appendHint(tooltip, JeiPlusPlusConfig.AE2_BATCH_ENCODE_ALL_KEY.get(),
            "jei_plus_plus.ae2.batch_all_hint");
        return tooltip;
    }

    private static void appendHint(MutableComponent tooltip, String configured, String translation) {
        InputConstants.Key key = parseKey(configured);
        if (key != InputConstants.UNKNOWN) {
            tooltip.append("\n").append(Component.translatable(translation, key.getDisplayName()));
        }
    }

    static InputConstants.Key parseKey(String configured) {
        String name = configured.trim();
        if (name.equalsIgnoreCase("none")) return InputConstants.UNKNOWN;
        try {
            InputConstants.Key key = InputConstants.getKey(name);
            int code = key.getValue();
            return switch (key.getType()) {
                case KEYSYM -> code >= GLFW.GLFW_KEY_SPACE && code <= GLFW.GLFW_KEY_LAST
                    ? key : InputConstants.UNKNOWN;
                case MOUSE -> code > GLFW.GLFW_MOUSE_BUTTON_LEFT && code <= GLFW.GLFW_MOUSE_BUTTON_LAST
                    ? key : InputConstants.UNKNOWN;
                default -> InputConstants.UNKNOWN;
            };
        } catch (IllegalArgumentException ignored) {
            return InputConstants.UNKNOWN;
        }
    }

    private static boolean isDown(InputConstants.Key key, int defaultKey) {
        if (key == InputConstants.UNKNOWN) return false;
        int code = key.getValue();
        var window = Minecraft.getInstance().getWindow();
        if (key.getType() == InputConstants.Type.MOUSE) {
            return GLFW.glfwGetMouseButton(window.getWindow(), code) == GLFW.GLFW_PRESS;
        }
        // Keep Minecraft's interpretation of the default modifiers, including right-hand keys.
        if (code == defaultKey) {
            return defaultKey == GLFW.GLFW_KEY_LEFT_SHIFT
                ? Screen.hasShiftDown() : Screen.hasControlDown();
        }
        return InputConstants.isKeyDown(window.getWindow(), code);
    }
}
