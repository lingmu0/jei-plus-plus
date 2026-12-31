package com.lingmu0.JeiPlusPlusMod.client;

import com.lingmu0.JeiPlusPlusMod.JeiPlusPlus;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/** Resource-pack-driven textures for the creative-tab bar and selector modal. */
final class CreativeTabTextures {
    static final Identifier BAR_BACKGROUND = texture("creative_tab_bar_background.png");
    static final Identifier TAB = texture("creative_tab.png");
    static final Identifier TAB_HOVERED = texture("creative_tab_hovered.png");
    static final Identifier TAB_SELECTED = texture("creative_tab_selected.png");
    static final Identifier TAB_ALL = texture("creative_tab_all.png");

    static final Identifier PREV = texture("creative_tab_prev.png");
    static final Identifier PREV_HOVERED = texture("creative_tab_prev_hovered.png");
    static final Identifier PREV_DISABLED = texture("creative_tab_prev_disabled.png");
    static final Identifier NEXT = texture("creative_tab_next.png");
    static final Identifier NEXT_HOVERED = texture("creative_tab_next_hovered.png");
    static final Identifier NEXT_DISABLED = texture("creative_tab_next_disabled.png");

    static final Identifier SELECTOR_BACKGROUND = texture("creative_tab_selector_background.png");
    static final Identifier SELECTOR_CELL = texture("creative_tab_selector_cell.png");
    static final Identifier SELECTOR_CELL_HOVERED = texture("creative_tab_selector_cell_hovered.png");
    static final Identifier SELECTOR_CELL_SELECTED = texture("creative_tab_selector_cell_selected.png");
    static final Identifier SELECTOR_CELL_PINNED = texture("creative_tab_selector_cell_pinned.png");
    static final Identifier SELECTOR_PIN = texture("creative_tab_selector_pin.png");
    static final Identifier SELECTOR_CLOSE = texture("creative_tab_selector_close.png");
    static final Identifier SELECTOR_CLOSE_HOVERED = texture("creative_tab_selector_close_hovered.png");
    static final Identifier SELECTOR_PREV = texture("creative_tab_selector_prev.png");
    static final Identifier SELECTOR_PREV_HOVERED = texture("creative_tab_selector_prev_hovered.png");
    static final Identifier SELECTOR_PREV_DISABLED = texture("creative_tab_selector_prev_disabled.png");
    static final Identifier SELECTOR_NEXT = texture("creative_tab_selector_next.png");
    static final Identifier SELECTOR_NEXT_HOVERED = texture("creative_tab_selector_next_hovered.png");
    static final Identifier SELECTOR_NEXT_DISABLED = texture("creative_tab_selector_next_disabled.png");

    private CreativeTabTextures() {
    }

    static void drawTexture(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, int width, int height) {
        if (width <= 0 || height <= 0) {
            return;
        }
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0.0F, 0.0F, width, height, width, height, width, height);
    }

    static void drawNineSlice(
        GuiGraphicsExtractor graphics,
        Identifier texture,
        int x,
        int y,
        int width,
        int height,
        int texWidth,
        int texHeight,
        int border
    ) {
        if (width <= 0 || height <= 0) {
            return;
        }
        int b = Math.max(0, Math.min(border, Math.min(width / 2, height / 2)));
        int srcBorder = Math.max(0, Math.min(border, Math.min(texWidth / 2, texHeight / 2)));
        if (b == 0 || srcBorder == 0) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0.0F, 0.0F, width, height, texWidth, texHeight, texWidth, texHeight);
            return;
        }
        int centerW = width - b * 2;
        int centerH = height - b * 2;
        int srcCenterW = texWidth - srcBorder * 2;
        int srcCenterH = texHeight - srcBorder * 2;

        // Corners
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0, 0, b, b, srcBorder, srcBorder, texWidth, texHeight);
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x + width - b, y, texWidth - srcBorder, 0, b, b, srcBorder, srcBorder, texWidth, texHeight);
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y + height - b, 0, texHeight - srcBorder, b, b, srcBorder, srcBorder, texWidth, texHeight);
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x + width - b, y + height - b,
            texWidth - srcBorder, texHeight - srcBorder, b, b, srcBorder, srcBorder, texWidth, texHeight);

        // Edges
        if (centerW > 0 && srcCenterW > 0) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x + b, y, srcBorder, 0, centerW, b, srcCenterW, srcBorder, texWidth, texHeight);
            graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x + b, y + height - b,
                srcBorder, texHeight - srcBorder, centerW, b, srcCenterW, srcBorder, texWidth, texHeight);
        }
        if (centerH > 0 && srcCenterH > 0) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y + b, 0, srcBorder, b, centerH, srcBorder, srcCenterH, texWidth, texHeight);
            graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x + width - b, y + b,
                texWidth - srcBorder, srcBorder, b, centerH, srcBorder, srcCenterH, texWidth, texHeight);
        }

        // Center
        if (centerW > 0 && centerH > 0 && srcCenterW > 0 && srcCenterH > 0) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x + b, y + b,
                srcBorder, srcBorder, centerW, centerH, srcCenterW, srcCenterH, texWidth, texHeight);
        }
    }

    private static Identifier texture(String name) {
        return Identifier.fromNamespaceAndPath(JeiPlusPlus.MODID, "textures/gui/" + name);
    }
}
