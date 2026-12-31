package com.lingmu0.JeiPlusPlusMod.client;

import com.lingmu0.JeiPlusPlusMod.JeiPlusPlus;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/** Resource-pack-driven textures for the creative-tab bar and selector modal. */
final class CreativeTabTextures {
    static final ResourceLocation BAR_BACKGROUND = texture("creative_tab_bar_background.png");
    static final ResourceLocation TAB = texture("creative_tab.png");
    static final ResourceLocation TAB_HOVERED = texture("creative_tab_hovered.png");
    static final ResourceLocation TAB_SELECTED = texture("creative_tab_selected.png");
    static final ResourceLocation TAB_ALL = texture("creative_tab_all.png");

    static final ResourceLocation PREV = texture("creative_tab_prev.png");
    static final ResourceLocation PREV_HOVERED = texture("creative_tab_prev_hovered.png");
    static final ResourceLocation PREV_DISABLED = texture("creative_tab_prev_disabled.png");
    static final ResourceLocation NEXT = texture("creative_tab_next.png");
    static final ResourceLocation NEXT_HOVERED = texture("creative_tab_next_hovered.png");
    static final ResourceLocation NEXT_DISABLED = texture("creative_tab_next_disabled.png");

    static final ResourceLocation SELECTOR_BACKGROUND = texture("creative_tab_selector_background.png");
    static final ResourceLocation SELECTOR_CELL = texture("creative_tab_selector_cell.png");
    static final ResourceLocation SELECTOR_CELL_HOVERED = texture("creative_tab_selector_cell_hovered.png");
    static final ResourceLocation SELECTOR_CELL_SELECTED = texture("creative_tab_selector_cell_selected.png");
    static final ResourceLocation SELECTOR_CELL_PINNED = texture("creative_tab_selector_cell_pinned.png");
    static final ResourceLocation SELECTOR_PIN = texture("creative_tab_selector_pin.png");
    static final ResourceLocation SELECTOR_CLOSE = texture("creative_tab_selector_close.png");
    static final ResourceLocation SELECTOR_CLOSE_HOVERED = texture("creative_tab_selector_close_hovered.png");
    static final ResourceLocation SELECTOR_PREV = texture("creative_tab_selector_prev.png");
    static final ResourceLocation SELECTOR_PREV_HOVERED = texture("creative_tab_selector_prev_hovered.png");
    static final ResourceLocation SELECTOR_PREV_DISABLED = texture("creative_tab_selector_prev_disabled.png");
    static final ResourceLocation SELECTOR_NEXT = texture("creative_tab_selector_next.png");
    static final ResourceLocation SELECTOR_NEXT_HOVERED = texture("creative_tab_selector_next_hovered.png");
    static final ResourceLocation SELECTOR_NEXT_DISABLED = texture("creative_tab_selector_next_disabled.png");

    private CreativeTabTextures() {
    }

    static void drawTexture(GuiGraphics graphics, ResourceLocation texture, int x, int y, int width, int height) {
        if (width <= 0 || height <= 0) {
            return;
        }
        prepareRenderState();
        graphics.blit(texture, x, y, width, height, 0.0F, 0.0F, width, height, width, height);
    }

    static void drawNineSlice(
        GuiGraphics graphics,
        ResourceLocation texture,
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
        prepareRenderState();
        int b = Math.max(0, Math.min(border, Math.min(width / 2, height / 2)));
        int srcBorder = Math.max(0, Math.min(border, Math.min(texWidth / 2, texHeight / 2)));
        if (b == 0 || srcBorder == 0) {
            graphics.blit(texture, x, y, width, height, 0.0F, 0.0F, texWidth, texHeight, texWidth, texHeight);
            return;
        }
        int centerW = width - b * 2;
        int centerH = height - b * 2;
        int srcCenterW = texWidth - srcBorder * 2;
        int srcCenterH = texHeight - srcBorder * 2;

        // Corners
        graphics.blit(texture, x, y, b, b, 0, 0, srcBorder, srcBorder, texWidth, texHeight);
        graphics.blit(texture, x + width - b, y, b, b, texWidth - srcBorder, 0, srcBorder, srcBorder, texWidth, texHeight);
        graphics.blit(texture, x, y + height - b, b, b, 0, texHeight - srcBorder, srcBorder, srcBorder, texWidth, texHeight);
        graphics.blit(texture, x + width - b, y + height - b, b, b,
            texWidth - srcBorder, texHeight - srcBorder, srcBorder, srcBorder, texWidth, texHeight);

        // Edges
        if (centerW > 0 && srcCenterW > 0) {
            graphics.blit(texture, x + b, y, centerW, b, srcBorder, 0, srcCenterW, srcBorder, texWidth, texHeight);
            graphics.blit(texture, x + b, y + height - b, centerW, b,
                srcBorder, texHeight - srcBorder, srcCenterW, srcBorder, texWidth, texHeight);
        }
        if (centerH > 0 && srcCenterH > 0) {
            graphics.blit(texture, x, y + b, b, centerH, 0, srcBorder, srcBorder, srcCenterH, texWidth, texHeight);
            graphics.blit(texture, x + width - b, y + b, b, centerH,
                texWidth - srcBorder, srcBorder, srcBorder, srcCenterH, texWidth, texHeight);
        }

        // Center
        if (centerW > 0 && centerH > 0 && srcCenterW > 0 && srcCenterH > 0) {
            graphics.blit(texture, x + b, y + b, centerW, centerH,
                srcBorder, srcBorder, srcCenterW, srcCenterH, texWidth, texHeight);
        }
    }

    private static void prepareRenderState() {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(JeiPlusPlus.MODID, "textures/gui/" + name);
    }
}
