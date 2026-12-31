package eu.midnightdust.blur.animations.impl;

import eu.midnightdust.blur.Blur;
import eu.midnightdust.blur.animations.AbstractAnimationHandler;
import eu.midnightdust.blur.animations.IAnimationHandler;
import eu.midnightdust.blur.config.BlurConfig;
import net.minecraft.client.Minecraft;

public class BlurRadiusAnimationHandler extends AbstractAnimationHandler<BlurRadiusAnimationTarget> implements IAnimationHandler<BlurRadiusAnimationTarget> {
    boolean prevReducedBlur = Blur.inGameScreen;
    public boolean terrainOnlyBlur = false;

    public BlurRadiusAnimationHandler() {
        super(BlurConfig.blurTitleScreen ? BlurRadiusAnimationTarget.FadeIn : BlurRadiusAnimationTarget.FadeOut);
    }

    private boolean shouldBlurTerrainOnly() {
        //? if > 1.21.5 {
            return BlurConfig.excludeHudFromBlur && (Minecraft.getInstance().level != null && Blur.inGameScreen);
        //?} else {
        /*return false;
        *///?}
    }

    @Override
    public void updateAnimation(float deltaSeconds, BlurConfig.Easing easing) {
        if (BlurConfig.reduceInGameBlur && Blur.inGameScreen != prevReducedBlur) {
            // force a new animation since reducedBlur changed
            if (pendingTarget == null) pendingTarget = getTarget();
            prevReducedBlur = Blur.inGameScreen;
        }
        super.updateAnimation(deltaSeconds, easing);
        // by the end of the animation we just force the pending terrainOnlyBlur
        // if it's not the correct value at this point, there was no possible way to have a smooth-ish animation
        if (getTimeState() > 0.8 && getTimeState() < 0.9999) {
            terrainOnlyBlur = shouldBlurTerrainOnly();
        }
    }

    @Override
    public void initNewTarget(float deltaSeconds, BlurConfig.Easing easing) {
        if (getCurrentValue() < (0.3 * (BlurConfig.reduceInGameBlur && Blur.inGameScreen ? 0.5 : 1.0))) {
            // only flip terrainOnlyBlur when it is less noticeable
            terrainOnlyBlur = shouldBlurTerrainOnly();
        }
        super.initNewTarget(deltaSeconds, easing);
    }
}
