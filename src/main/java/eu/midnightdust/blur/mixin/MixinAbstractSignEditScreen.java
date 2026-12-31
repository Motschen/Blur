package eu.midnightdust.blur.mixin;

import eu.midnightdust.blur.Blur;
import eu.midnightdust.blur.config.BlurConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractSignEditScreen.class)
public class MixinAbstractSignEditScreen extends Screen {
    protected MixinAbstractSignEditScreen(Component title) {
        super(title);
    }

    // forces sign edit screen to also render a blurred background
    @Inject(method = /*? if >=26.4 {*/"extractBackground"/*?} elif >= 26.1 {*//*"extractRenderState"*//*?} elif > 1.21.5 {*//*"render"*//*?} else {*/ /*"extractBackground" *//*?}*/, at = @At(value = "TAIL"))
    private void blur$extractBackground(GuiGraphicsExtractor context/*? if < 26.4 {*/ /*, int mouseX, int mouseY, float delta *//*?}*/, CallbackInfo ci) {
        if (BlurConfig.reduceInGameBlur) Blur.reducedBlur = true;
        if (BlurConfig.blurSigns && Blur.canBlur(context)) this.extractBlurredBackground(/*? if > 1.21.5 {*/ context /*?} elif <= 1.21.1 {*/ /*delta *//*?}*/);
    }
}
