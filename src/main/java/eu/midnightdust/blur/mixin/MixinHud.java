package eu.midnightdust.blur.mixin;

//? if > 1.21.5 {
import eu.midnightdust.blur.Blur;
import eu.midnightdust.blur.config.BlurConfig;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >= 26.2 {
import net.minecraft.client.gui.Hud;
//?} else {
/*import net.minecraft.client.gui.Gui;
*///?}

//? if >= 26.2 {
@Mixin(Hud.class)
//?} else {
/*@Mixin(Gui.class)
*///?}
public class MixinHud {
    @Inject(method = /*? if < 26.1 {*//* "renderCrosshair" *//*?} else {*/ "extractCrosshair" /*?}*/, at = @At("HEAD"), cancellable = true)
    //~ if >= 26.1 'GuiGraphics' -> 'GuiGraphicsExtractor'
    private void blur$hideCrosshairBehindScreen(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (BlurConfig.excludeHudFromBlur && Blur.getCurrentScreen() != null) {
            ci.cancel();
        }
    }
}
//?} else {
/*import eu.midnightdust.core.MidnightLib;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(MidnightLib.class)
public interface MixinHud {
}
*///?}
