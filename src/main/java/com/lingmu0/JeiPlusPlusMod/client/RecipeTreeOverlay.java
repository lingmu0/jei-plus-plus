package com.lingmu0.JeiPlusPlusMod.client;

import com.lingmu0.JeiPlusPlusMod.JeiPlusPlusConfig;
import com.lingmu0.JeiPlusPlusMod.mixin.RecipeGuiLayoutsAccessor;
import com.mojang.blaze3d.systems.RenderSystem;
import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.common.Internal;
import mezz.jei.gui.recipes.RecipeGuiLayouts;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/** Draws and routes tree/default actions for JEI 15.x recipe layouts. */
public final class RecipeTreeOverlay {
    private static final int BUTTON_SIZE = 13;
    private static final int BUTTON_GAP = 2;

    private RecipeTreeOverlay() {
    }

    public static void draw(RecipeGuiLayouts layouts, GuiGraphics graphics, int mouseX, int mouseY) {
        if (!isOverlayEnabled()) return;
        for (LayoutWrapper wrapper : wrappers(layouts)) {
            IRecipeLayoutDrawable<?> layout = wrapper.layout();
            RecipeTreeData.RecipeSnapshot snapshot = RecipeTreeData.snapshot(layout).orElse(null);
            if (snapshot == null) {
                continue;
            }

            Rect2i treeArea = buttonArea(wrapper, 0);
            Rect2i defaultArea = buttonArea(wrapper, 1);
            boolean treeHovered = contains(treeArea, mouseX, mouseY);
            boolean defaultHovered = contains(defaultArea, mouseX, mouseY);
            drawButton(graphics, treeArea, treeHovered, RecipeTreeSession.isCurrentResolution(layout));
            RecipeTreeIcons.drawTree(graphics, treeArea.getX() + 2, treeArea.getY() + 2);

            RecipeTreeDefaults.Status status = RecipeTreeDefaults.getStatus(snapshot);
            drawButton(graphics, defaultArea, defaultHovered, status == RecipeTreeDefaults.Status.FULL);
            RecipeTreeIcons.drawDefault(graphics, defaultArea.getX() + 2, defaultArea.getY() + 2);
        }
    }

    public static boolean drawTooltip(RecipeGuiLayouts layouts, GuiGraphics graphics, int mouseX, int mouseY) {
        if (!isOverlayEnabled()) return false;
        for (LayoutWrapper wrapper : wrappers(layouts)) {
            boolean treeHovered = contains(buttonArea(wrapper, 0), mouseX, mouseY);
            if (!treeHovered && !contains(buttonArea(wrapper, 1), mouseX, mouseY)) continue;

            IRecipeLayoutDrawable<?> layout = wrapper.layout();
            RecipeTreeData.RecipeSnapshot snapshot = RecipeTreeData.snapshot(layout).orElse(null);
            if (snapshot == null) continue;

            String key;
            if (treeHovered) {
                key = RecipeTreeSession.isCurrentResolution(layout)
                    ? "jei_plus_plus.recipe_tree.clear_resolution_button"
                    : (RecipeTreeSession.canResolve(layout)
                        ? "jei_plus_plus.recipe_tree.resolve_button"
                        : "jei_plus_plus.recipe_tree.button");
            } else {
                key = switch (RecipeTreeDefaults.getStatus(snapshot)) {
                    case FULL -> "jei_plus_plus.recipe_tree.default.unset";
                    case PARTIAL -> "jei_plus_plus.recipe_tree.default.partial";
                    case EMPTY -> "jei_plus_plus.recipe_tree.default.set";
                };
            }
            graphics.renderTooltip(Minecraft.getInstance().font, Component.translatable(key), mouseX, mouseY);
            return true;
        }
        return false;
    }

    public static boolean canClick(RecipeGuiLayouts layouts, double mouseX, double mouseY) {
        if (!isOverlayEnabled()) return false;
        for (LayoutWrapper wrapper : wrappers(layouts)) {
            if ((contains(buttonArea(wrapper, 0), mouseX, mouseY)
                || contains(buttonArea(wrapper, 1), mouseX, mouseY))
                && RecipeTreeData.snapshot(wrapper.layout()).isPresent()) return true;
        }
        return false;
    }

    public static boolean click(RecipeGuiLayouts layouts, double mouseX, double mouseY, int button) {
        if (!isOverlayEnabled() || button != 0) {
            return false;
        }
        for (LayoutWrapper wrapper : wrappers(layouts)) {
            IRecipeLayoutDrawable<?> layout = wrapper.layout();
            RecipeTreeData.RecipeSnapshot snapshot = RecipeTreeData.snapshot(layout).orElse(null);
            if (snapshot == null) {
                continue;
            }
            if (contains(buttonArea(wrapper, 0), mouseX, mouseY)) {
                RecipeTreeScreen.openFromRecipeButton(layout);
                return true;
            }
            if (contains(buttonArea(wrapper, 1), mouseX, mouseY)) {
                RecipeTreeDefaults.toggle(snapshot);
                return true;
            }
        }
        return false;
    }

    /** Reserves the width needed by the visible fallback controls. */
    public static int extraWidth(RecipeGuiLayouts layouts, int baseWidth) {
        if (!isOverlayEnabled()) return 0;

        int requiredWidth = baseWidth;
        for (LayoutWrapper wrapper : wrappers(layouts)) {
            if (RecipeTreeData.snapshot(wrapper.layout()).isEmpty()) {
                continue;
            }
            Rect2i rect = wrapper.layout().getRect();
            Rect2i bordered = wrapper.layout().getRectWithBorder();
            Rect2i last = buttonArea(wrapper, 1);
            int leftBorder = rect.getX() - bordered.getX();
            int right = last.getX() + last.getWidth() - rect.getX();
            requiredWidth = Math.max(requiredWidth, leftBorder + right);
        }
        return Math.max(0, requiredWidth - baseWidth);
    }

    private static boolean isOverlayEnabled() {
        return !DirectoryRecipePlugin.usesNativeRecipeButtons() && JeiPlusPlusConfig.RECIPE_TREE_ENABLED.get();
    }

    private static List<LayoutWrapper> wrappers(RecipeGuiLayouts layouts) {
        List<LayoutWrapper> result = new ArrayList<>();
        for (Object wrapper : ((RecipeGuiLayoutsAccessor) layouts).jeiPlusPlus$getRecipeLayoutsWithButtons()) {
            LayoutWrapper view = LayoutWrapper.create(wrapper);
            if (view != null) {
                result.add(view);
            }
        }
        return result;
    }

    private static Rect2i buttonArea(LayoutWrapper wrapper, int index) {
        IRecipeLayoutDrawable<?> layout = wrapper.layout();
        Rect2i bookmark = wrapper.bookmarkVisible() ? layout.getRecipeBookmarkButtonArea() : null;
        return findButtonArea(layout.getRect(), layout.getRectWithBorder().getHeight(),
            layout.getRecipeTransferButtonArea(), wrapper.transferVisible(), bookmark, index);
    }

    static Rect2i findButtonArea(Rect2i recipe, int borderedHeight, Rect2i transfer,
                                 boolean transferVisible, @Nullable Rect2i bookmark, int index) {
        // Older JEI keeps the bookmark in a fixed position even when transfer is hidden.
        boolean hasTransferArea = transfer.getWidth() > 0 && transfer.getHeight() > 0;
        int width = hasTransferArea ? transfer.getWidth() : BUTTON_SIZE;
        int height = hasTransferArea ? transfer.getHeight() : BUTTON_SIZE;
        int x = hasTransferArea ? transfer.getX() : recipe.getWidth() + BUTTON_GAP;
        int y = hasTransferArea ? transfer.getY() : recipe.getHeight() - height;
        int maxRows = Math.max(1, (borderedHeight + BUTTON_GAP) / (height + BUTTON_GAP));

        for (int slot = 0; ; slot++) {
            Rect2i area = new Rect2i(
                x + (slot / maxRows) * (width + BUTTON_GAP),
                y - (slot % maxRows) * (height + BUTTON_GAP),
                width, height);
            if ((transferVisible && overlaps(area, transfer)) || overlaps(area, bookmark)) continue;
            if (index == 0) {
                return new Rect2i(recipe.getX() + area.getX(), recipe.getY() + area.getY(), width, height);
            }
            index--;
        }
    }

    private static boolean overlaps(Rect2i area, @Nullable Rect2i other) {
        return other != null && other.getWidth() > 0 && other.getHeight() > 0
            && area.getX() < other.getX() + other.getWidth() && other.getX() < area.getX() + area.getWidth()
            && area.getY() < other.getY() + other.getHeight() && other.getY() < area.getY() + area.getHeight();
    }

    private static void drawButton(GuiGraphics graphics, Rect2i area, boolean hovered, boolean pressed) {
        // Use JEI's own nine-slice button texture so the extra controls have
        // the same border, hover, disabled, and pressed appearance as the
        // native bookmark/transfer buttons.
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        Internal.getTextures().getButtonForState(pressed, true, hovered)
            .draw(graphics, area.getX(), area.getY(), area.getWidth(), area.getHeight());
    }

    private static boolean contains(Rect2i area, double mouseX, double mouseY) {
        return mouseX >= area.getX() && mouseX < area.getX() + area.getWidth()
            && mouseY >= area.getY() && mouseY < area.getY() + area.getHeight();
    }

    /**
     * JEI 15.21 stores a concrete RecipeLayoutWithButtons record, while
     * 15.48 stores IRecipeLayoutWithButtons and may include an errored wrapper.
     * Reflect only the stable concrete controls and skip errored layouts.
     */
    private record LayoutWrapper(
        IRecipeLayoutDrawable<?> layout,
        boolean transferVisible,
        boolean bookmarkVisible
    ) {
        private static LayoutWrapper create(Object wrapper) {
            IRecipeLayoutDrawable<?> layout = invokeLayout(wrapper, "getRecipeLayout", "recipeLayout");
            Object transferButton = invoke(wrapper, "transferButton");
            Object bookmarkButton = invoke(wrapper, "bookmarkButton");
            if (layout == null) return null;
            if (transferButton == null || bookmarkButton == null) {
                // Interaction-based JEI replaced the record controls with an ordered button list.
                Object controls = JeiReflectionCompat.readField(wrapper, "buttons");
                if (!(controls instanceof List<?> buttons)) return null;
                return new LayoutWrapper(layout,
                    !buttons.isEmpty() && Boolean.TRUE.equals(JeiReflectionCompat.tryInvoke(buttons.get(0), "isVisible")),
                    buttons.size() > 1 && Boolean.TRUE.equals(JeiReflectionCompat.tryInvoke(buttons.get(1), "isVisible")));
            }
            return new LayoutWrapper(
                layout,
                invokeBoolean(transferButton, "isVisible"),
                invokeBoolean(bookmarkButton, "isVisible")
            );
        }

        private static IRecipeLayoutDrawable<?> invokeLayout(Object target, String... names) {
            for (String name : names) {
                Object value = invoke(target, name);
                if (value instanceof IRecipeLayoutDrawable<?> layout) {
                    return layout;
                }
            }
            return null;
        }

        private static Object invoke(Object target, String name) {
            try {
                Method method = target.getClass().getMethod(name);
                return method.invoke(target);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                return null;
            }
        }

        private static boolean invokeBoolean(Object target, String name) {
            return Boolean.TRUE.equals(invoke(target, name));
        }
    }
}
