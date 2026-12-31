package eu.midnightdust.blur.animations.impl;

import eu.midnightdust.blur.Blur;
import eu.midnightdust.blur.animations.IEnumAnimationTarget;
import eu.midnightdust.blur.config.BlurConfig;

public enum BlurRadiusAnimationTarget implements IEnumAnimationTarget {
    FadeIn(1.0F),
    FadeOut(0.0F);

    private final float target;

    BlurRadiusAnimationTarget(float target) {
        this.target = target;
    }

    public float getTargetValue() {
        if (Blur.inGameScreen && BlurConfig.reduceInGameBlur) {
            return target * 0.5F;
        }
        return target;
    }

    @Override
    public int getAnimationTimeMillis() {
        if (this == BlurRadiusAnimationTarget.FadeIn)
            return BlurConfig.fadeTimeMillis;
        else
            return BlurConfig.fadeOutTimeMillis;
    }
}
