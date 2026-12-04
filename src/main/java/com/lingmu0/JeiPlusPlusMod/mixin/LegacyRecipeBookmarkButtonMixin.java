package com.lingmu0.JeiPlusPlusMod.mixin;

import com.lingmu0.JeiPlusPlusMod.JeiPlusPlusConfig;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.gui.elements.GuiIconToggleButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hides the recipe bookmark widget on JEI builds with separate side buttons. */
@Pseudo
@Mixin(targets = "mezz.jei.gui.recipes.RecipeBookmarkButton", remap = false)
public abstract class LegacyRecipeBookmarkButtonMixin extends GuiIconToggleButton {
    protected LegacyRecipeBookmarkButtonMixin(IDrawable offIcon, IDrawable onIcon) {
        super(offIcon, onIcon);
    }

    @Inject(method = "<init>", at = @At("RETURN"), remap = false)
    private void jeiPlusPlus$hideBookmarkWidget(CallbackInfo ci) {
        if (JeiPlusPlusConfig.HIDE_RECIPE_BOOKMARK_BUTTON.get()) {
            button.visible = false;
            button.active = false;
        }
    }

    @Inject(method = "draw", at = @At("HEAD"), cancellable = true, remap = false)
    private void jeiPlusPlus$hideBookmarkDrawing(CallbackInfo ci) {
        if (JeiPlusPlusConfig.HIDE_RECIPE_BOOKMARK_BUTTON.get()) {
            ci.cancel();
        }
    }
}
