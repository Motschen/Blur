package eu.midnightdust.blur;

import eu.midnightdust.blur.animations.impl.*;
import eu.midnightdust.blur.config.BlurConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.awt.*;

import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.AccessibilityOptionsScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import org.jetbrains.annotations.Nullable;
import org.joml.Math;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

//? if > 1.21.5 {
import eu.midnightdust.blur.mixin.GuiRenderStateGetter;
import eu.midnightdust.blur.mixin.GuiRenderStateAccessor;
import org.joml.Matrix3x2f;
//?} else {
/*import org.joml.Matrix4f;
*///?}

//? fabric {
import net.fabricmc.api.ModInitializer;
//?} else if neoforge {
/*import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
*///?}


public class Blur /*? if fabric{*/ implements ModInitializer /*?}*/ {
    public static final String MOD_ID = "blur";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static void init() {
        BlurConfig.register(MOD_ID, BlurConfig.class);
        if (BlurConfig.configVersion < 3) {
            BlurConfig.forceEnabledScreens.add("mezz.jei.gui.recipes.RecipesGui");
            BlurConfig.forceEnabledScreens.add("me.shedaniel.rei.impl.client.gui.screen.DefaultDisplayViewingScreen");
            BlurConfig.configVersion = 3;
            BlurConfig.write(MOD_ID);
        }
    }

    public static Minecraft minecraft = Minecraft.getInstance();

    public static final BlurRadiusAnimationHandler blurRadiusAnimation = new BlurRadiusAnimationHandler();
    public static final BackgroundAlphaAnimationHandler backgroundAlphaAnimation = new BackgroundAlphaAnimationHandler();
    public static final GradientAnimationHandler gradientAnimation = new GradientAnimationHandler();

    public static boolean isProcessingRenderPass = false;
    public static boolean forceRenderedBackground = false;
    public static boolean inGameScreen = false;

    public static float getGameTimeDeltaTicks() {
        //? if >= 1.21.5 {
        return minecraft.getDeltaTracker().getGameTimeDeltaTicks();
        //?} else {
        /*return minecraft.getTimer().getGameTimeDeltaTicks();
        *///?}
    }

    public static float getRealtimeDeltaTicks() {
        //? if >= 1.21.5 {
        return minecraft.getDeltaTracker().getRealtimeDeltaTicks();
        //?} else {
        /*return minecraft.getTimer().getRealtimeDeltaTicks();
         *///?}
    }

    public static @Nullable Screen getCurrentScreen() {
        //? if >= 26.2 {
        return minecraft.gui.screen();
        //?} else {
        /*return minecraft.screen;
         *///?}
    }

    public static boolean canBlur(GuiGraphicsExtractor graphics) {
        //? if > 1.21.5 {
        return ((GuiRenderStateAccessor) ((GuiRenderStateGetter) graphics).getGuiRenderState()).getFirstStratumAfterBlur() == Integer.MAX_VALUE;
        //?} else {
        /*return true;
         *///?}
    }

    public static void onRender() {
        // by this time we have no idea whether the screen has a background or not, so we assume we should fade out all
        // animations
        if (minecraft == null) {
            minecraft = Minecraft.getInstance();
        };

        if (getCurrentScreen() != null) {
            Blur.LOGGER.debug("onRender: {}", getCurrentScreen().getClass().getCanonicalName());
        } else {
            Blur.LOGGER.debug("onRender: null");
        }
        if (!isProcessingRenderPass) {
            isProcessingRenderPass = true;
            blurRadiusAnimation.setTarget(BlurRadiusAnimationTarget.FadeOut);
            backgroundAlphaAnimation.setTarget(BackgroundAlphaAnimationTarget.FadeOut);
            forceRenderedBackground = false;
            inGameScreen = false;
        } else {
            Blur.LOGGER.debug("onRender has been called multiple times in one render pass: {}, " +
                            "blur radius animation target: {}, background alpha animation target: {}",
                    getCurrentScreen(), blurRadiusAnimation.getTarget(), backgroundAlphaAnimation.getTarget()
            );
        }
    }

    public static void extractBlurredBackground(GuiGraphicsExtractor context) {
        if (blurRadiusAnimation.getCurrentValue() < 0.001F) return; // there's no blur to apply

        //? if > 1.21.5 {
        if (Blur.canBlur(context))
            context.blurBeforeThisStratum();
        //?} else {
            /*minecraft.gameRenderer.processBlurEffect(/^? if <= 1.21.1 {^/ /^getGameTimeDeltaTicks() ^//^?}^/);
            /^? if <= 1.21.1 {^/ /^minecraft.getMainRenderTarget().bindWrite(false); ^//^?}^/
        *///?}
    }

    public static void extractBackground(GuiGraphicsExtractor context) {
        //? if > 1.21.5 {
        context.nextStratum();  // actually draw the background on EVERYTHING behind it
        //?}
        if (!forceRenderedBackground) {
            Blur.extractBlurredBackground(context);
            Blur.renderRotatedGradient(context);
            forceRenderedBackground = true;
        } else {
            Blur.LOGGER.debug("extractBackground has been called multiple times in one render pass: {}, " +
                            "blur radius animation target: {}, background alpha animation target: {}",
                    getCurrentScreen(), blurRadiusAnimation.getTarget(), backgroundAlphaAnimation.getTarget()
            );
        }
    }

    public static int getBackgroundGradiantColor(boolean second) {
        Color color = second ? gradientAnimation.getSecoundColor() : gradientAnimation.getFirstColor();
        int red = color.getRed();
        int green = color.getGreen();
        int blue = color.getBlue();
        int alpha = (int) (backgroundAlphaAnimation.getCurrentValue() * color.getAlpha());
        return alpha << 24 | red << 16 | green << 8 | blue;
    }

    public static int getBackgroundGradiantRotation() {
        return (int) gradientAnimation.getRotation();
    }

    public static void renderRotatedGradient(GuiGraphicsExtractor context) {
        if (!BlurConfig.useGradient || backgroundAlphaAnimation.getCurrentValue() < 0.001F) return;  // there's no gradient to draw

        int width = context.guiWidth();
        int height = context.guiHeight();

        float diagonal = Math.sqrt((float) width*width + height*height);
        int smallestDimension = Math.min(width, height);
        float rotation = Math.toRadians(getBackgroundGradiantRotation());
        int first_color = getBackgroundGradiantColor(false);
        int second_color = getBackgroundGradiantColor(true);

        //? if > 1.21.5 {
        context.pose().pushMatrix();
        Matrix3x2f posMatrix = context.pose();
        posMatrix.rotate(rotation);
        posMatrix.setTranslation(width / 2f, height / 2f); // Make the gradient's center the pivot point
        posMatrix.scale(diagonal / smallestDimension); // Scales the gradient to the maximum diagonal value needed
        context.fillGradient(-width / 2, -height / 2, width / 2, height / 2, first_color, second_color); // Actually draw the gradient
        context.pose().popMatrix();
        //?} else {
        /*context.pose().pushPose();
        Matrix4f posMatrix = context.pose().last().pose();
        posMatrix.rotateZ(rotation);
        posMatrix.setTranslation(width / 2f, height / 2f, -1000); // Make the gradient's center the pivot point
        posMatrix.scale(diagonal / smallestDimension); // Scales the gradient to the maximum diagonal value needed
        context.fillGradient(-width / 2, -height / 2, width / 2, height / 2, first_color, second_color); // Actually draw the gradient
        context.pose().popPose();
        *///?}
    }

    public static void updateAnimations() {
        float deltaTimeSeconds = getRealtimeDeltaTicks() / 20F;
        blurRadiusAnimation.updateAnimation(deltaTimeSeconds, BlurConfig.blurAnimationCurve);
        backgroundAlphaAnimation.updateAnimation(deltaTimeSeconds, BlurConfig.backgroundAnimationCurve);
        gradientAnimation.updateAnimation(deltaTimeSeconds, BlurConfig.backgroundAnimationCurve); // TODO: should we define another curve?
    }

    public static void onRenderEnd() {
        if (minecraft == null) {
            minecraft = Minecraft.getInstance();
        };

        if (getCurrentScreen() != null) {
            Blur.LOGGER.debug("onRenderEnd: {}", getCurrentScreen().getClass().getCanonicalName());
        } else {
            Blur.LOGGER.debug("onRenderEnd: null");
        }
        // by this time we must have determined whether the screen had a background or not, so we can handle the fade
        // animation calculations for this screen
        if (isProcessingRenderPass) {
            Blur.LOGGER.debug("processed render pass: {}," +
                            "blur radius animation target: {}, background alpha animation target: {}",
                    getCurrentScreen(), blurRadiusAnimation.getTarget(), backgroundAlphaAnimation.getTarget()
            );
            var screen = getCurrentScreen();

            String screenName = null;
            if (screen != null) {
                screenName = getCurrentScreen().getClass().getCanonicalName();
            }

            inGameScreen = screen != null && Minecraft.getInstance().level != null && !screen.isPauseScreen() && !(screen instanceof LevelLoadingScreen);

            // force a background fade-in animation for forceEnabledScreens
            if (screenName != null && BlurConfig.forceEnabledScreens.contains(screenName)) {
                blurRadiusAnimation.setTarget(BlurRadiusAnimationTarget.FadeIn);
                backgroundAlphaAnimation.setTarget(BackgroundAlphaAnimationTarget.FadeIn);
            }

            // force a background fade-out animation for forceDisabledScreens
            if (screenName != null && BlurConfig.forceDisabledScreens.contains(screenName)) {
                blurRadiusAnimation.setTarget(BlurRadiusAnimationTarget.FadeOut);
                backgroundAlphaAnimation.setTarget(BackgroundAlphaAnimationTarget.FadeOut);
            }

            // update gradientAnimation target from config
            gradientAnimation.setTarget(BlurConfig.rainbowMode ? GradientAnimationTarget.Rainbow : GradientAnimationTarget.Fixed);

            updateAnimations();

            isProcessingRenderPass = false;
        }  else {
            Blur.LOGGER.debug("onRenderEnd has been called multiple times in one render pass: {}," +
                            "blur radius animation target: {}, background alpha animation target: {}",
                    getCurrentScreen(), blurRadiusAnimation.getTarget(), backgroundAlphaAnimation.getTarget()
            );
        }
    }

    //? if fabric {
    @Override
    public void onInitialize() {
        Blur.init();
    }
    //?}

    //? if neoforge {
    /*@Mod(value = Blur.MOD_ID, dist = Dist.CLIENT)
    public static class BlurNeoForge {
        public BlurNeoForge() {
            Blur.init();
        }
    }
    *///?}
}
