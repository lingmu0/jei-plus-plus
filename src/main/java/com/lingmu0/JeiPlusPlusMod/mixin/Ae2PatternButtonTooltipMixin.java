package com.lingmu0.JeiPlusPlusMod.mixin;

import com.lingmu0.JeiPlusPlusMod.client.Ae2PatternShortcuts;
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Extend AE2's own encode-button tooltip without replacing its normal text. */
@Pseudo
@Mixin(targets = "appeng.client.gui.WidgetContainer", remap = false)
public abstract class Ae2PatternButtonTooltipMixin {
    @Inject(
        method = {
            "add(Ljava/lang/String;Lnet/minecraft/client/gui/components/AbstractWidget;)V",
            "add(Ljava/lang/String;Lnet/minecraft/class_339;)V"
        },
        at = @At("HEAD"),
        remap = false,
        require = 0
    )
    private void jeiPlusPlus$describePatternModifiers(String id, AbstractWidget widget, CallbackInfo ci) {
        if (!"encodePattern".equals(id)) return;
        widget.setMessage(Ae2PatternShortcuts.encodeTooltip(widget.getMessage()));
    }
}
