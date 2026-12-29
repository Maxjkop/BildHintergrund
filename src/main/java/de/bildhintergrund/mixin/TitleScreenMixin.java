package de.bildhintergrund.mixin;

import de.bildhintergrund.Hintergrund;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {
    protected TitleScreenMixin(Text title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void knoepfe(CallbackInfo ci) {
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Bilder-Ordner"), b -> Hintergrund.ordnerOeffnen())
                .dimensions(4, 4, 90, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Nächstes Bild"), b -> Hintergrund.naechstes())
                .dimensions(98, 4, 90, 20).build());
    }
}
