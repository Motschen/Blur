package eu.midnightdust.blur.mixin;

import eu.midnightdust.blur.Blur;
import eu.midnightdust.blur.config.BlurConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BookEditScreen.class)
public class MixinBookEditScreen extends Screen {
    protected MixinBookEditScreen(Component title) {
        super(title);
    }

    // forces book edit screen to also render a blurred background
    @Inject(
            method = "extractBackground",
            at = @At(
                    value = "INVOKE",
                    target =
                    /*? if >= 26.4 {*/
                            "Lnet/minecraft/client/gui/screens/Screen;extractBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"
                    /*?} elif > 1.21.8 {*/
                            /*"Lnet/minecraft/client/gui/screens/Screen;extractBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V"
                    *//*?} else {*/
                            /*"Lnet/minecraft/client/gui/screens/inventory/BookEditScreen;extractTransparentBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"
                    *//*?}*/
            )
    )
    private void blur$extractBackground(GuiGraphicsExtractor context/*? if < 26.4 {*/ /*, int mouseX, int mouseY, float delta *//*?}*/, CallbackInfo ci) {
        if (BlurConfig.reduceInGameBlur) Blur.reducedBlur = true;
        if (BlurConfig.blurBooks && Blur.canBlur(context)) this.extractBlurredBackground(/*? if > 1.21.5 {*/ context /*?} elif <= 1.21.1 {*/ /*delta *//*?}*/);
    }
}
