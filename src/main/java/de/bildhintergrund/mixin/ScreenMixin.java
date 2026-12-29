package de.bildhintergrund.mixin;

import de.bildhintergrund.Hintergrund;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class ScreenMixin {
    @Inject(method = "renderPanoramaBackground", at = @At("HEAD"), cancellable = true)
    private void bildStattPanorama(DrawContext context, float deltaTicks, CallbackInfo ci) {
        if (Hintergrund.zeichnen(context)) ci.cancel();
    }
}
