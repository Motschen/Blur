package eu.midnightdust.blur.mixin;

//? if > 1.21.5 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import eu.midnightdust.blur.config.BlurConfig;
import eu.midnightdust.blur.util.HudStrataTracker;
import java.util.ArrayList;
import java.util.List;
//~ if >= 26.1 'net.minecraft.client.gui.render.state.GuiRenderState' -> 'net.minecraft.client.renderer.state.gui.GuiRenderState'
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiRenderState.class)
public abstract class GuiRenderStateMixin implements HudStrataTracker {
    @Shadow
    private int firstStratumAfterBlur;

    @Shadow
    @Final
    private List<Object> strata;

    @Shadow
    public abstract void nextStratum();

    @Unique
    private final List<Object> blur$hudStrata = new ArrayList<>();

    @WrapMethod(method = "blurBeforeThisStratum")
    void blur$dontPanicOverMultipleBlurLayers(Operation<Void> original) {
        // Minecraft doesn't allow blurBeforeThisStratum to be called multiple times per frame,
        // and crashes when this function is called multiple times.
        //
        // we change the behavior, so when blurBeforeThisStratum is called multiple times, it only applies the last blur
        // layer and ignores the ones below it, resulting in the closest final image to what the programmer expects.
        //
        // Fixes all the "can only blur once per frame" crashes

        // reset firstStratumAfterBlur
        firstStratumAfterBlur = Integer.MAX_VALUE;

        // call the original function for compatibility with other mods that modify it
        original.call();

        if (BlurConfig.excludeHudFromBlur && !blur$hudStrata.isEmpty()) {
            strata.removeAll(blur$hudStrata);
            int blurIndex = strata.size() - 1;
            strata.addAll(blurIndex, blur$hudStrata);
            firstStratumAfterBlur = blurIndex;
        }
    }

    @Override
    public void blur$captureHud() {
        blur$hudStrata.clear();
        if (firstStratumAfterBlur != Integer.MAX_VALUE) return;
        blur$hudStrata.addAll(strata);
        nextStratum();
    }

    @Inject(method = "reset", at = @At("HEAD"))
    private void blur$resetHudStrata(CallbackInfo ci) {
        blur$hudStrata.clear();
    }
}
//?} else {
/*import eu.midnightdust.core.MidnightLib;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(MidnightLib.class)
public interface GuiRenderStateMixin {
}
*///?}
