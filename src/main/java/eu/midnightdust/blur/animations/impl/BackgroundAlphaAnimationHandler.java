package eu.midnightdust.blur.animations.impl;

import eu.midnightdust.blur.animations.AbstractAnimationHandler;
import eu.midnightdust.blur.animations.IAnimationHandler;
import eu.midnightdust.blur.config.BlurConfig;

public class BackgroundAlphaAnimationHandler extends AbstractAnimationHandler<BackgroundAlphaAnimationTarget> implements IAnimationHandler<BackgroundAlphaAnimationTarget> {
    public BackgroundAlphaAnimationHandler() {
        super(BlurConfig.darkenTitleScreen ? BackgroundAlphaAnimationTarget.FadeIn : BackgroundAlphaAnimationTarget.FadeOut);
    }
}
