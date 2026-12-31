package eu.midnightdust.blur.mixin;

//? if > 1.21.5 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import eu.midnightdust.blur.Blur;
import eu.midnightdust.blur.config.BlurConfig;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(GuiRenderState.class)
public abstract class GuiRenderStateMixin {
    @Shadow
    private int firstStratumAfterBlur;

    @Shadow
    @Final
    private List<Object> strata;

    @WrapMethod(method = "blurBeforeThisStratum")
    void blur$dontPanicOverMultipleBlurLayers(Operation<Void> original) {
        // Minecraft doesn't allow blurBeforeThisStratum to be called multiple times per frame,
        // and crashes when this function is called multiple times.
        //
        // we change the behavior, so when blurBeforeThisStratum is called multiple times, it only applies the top-most
        // blur stratum (assuming the Stratum list doesn't shrink), and ignore the ones below it, resulting in the
        // closest final image to blurring twice; which fixes all the "can only blur once per frame" crashes.


        // just blur after terrain to exclude hud from blur while in game
        if (BlurConfig.excludeHudFromBlur && Minecraft.getInstance().level != null && !(Blur.getCurrentScreen() instanceof PauseScreen)) {
            this.blur$blurAfterTerrainStratum();
            return;
        }

        // reset and call the original function for compatibility with other mods that modify it
        firstStratumAfterBlur = Integer.MAX_VALUE;
        original.call();
    }

    @Unique
    public void blur$blurAfterTerrainStratum() {
        if (strata.size() > 2) {
            firstStratumAfterBlur = 1;  // terrain is always the first stratum
        }
    }
}
//?} else {
/*import eu.midnightdust.core.MidnightLib;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(MidnightLib.class)
public interface GuiRenderStateMixin {
}
*///?}
