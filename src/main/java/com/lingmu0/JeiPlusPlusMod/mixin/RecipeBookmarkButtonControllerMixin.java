package com.lingmu0.JeiPlusPlusMod.mixin;

import com.lingmu0.JeiPlusPlusMod.JeiPlusPlusConfig;
import mezz.jei.api.gui.buttons.IButtonState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Applies the visibility setting to the native recipe bookmark controller. */
@Pseudo
@Mixin(targets = "mezz.jei.gui.recipes.RecipeBookmarkButtonController", remap = false)
public abstract class RecipeBookmarkButtonControllerMixin {
    @Inject(method = "initState", at = @At("RETURN"), remap = false)
    private void jeiPlusPlus$hideBookmarkWidget(IButtonState state, CallbackInfo ci) {
        if (JeiPlusPlusConfig.HIDE_RECIPE_BOOKMARK_BUTTON.get()) {
            state.setVisible(false);
            state.setActive(false);
        }
    }
}
