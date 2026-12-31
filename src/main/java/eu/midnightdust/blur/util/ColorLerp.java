package eu.midnightdust.blur.util;

import org.joml.Math;

import java.awt.*;

public class ColorLerp {
    public static Color lerpRGB(Color a, Color b, float alpha, float c) {
        return new Color(
                Math.lerp((a.getRed() / 255F), (b.getRed() / 255F), c),
                Math.lerp((a.getGreen() / 255F), (b.getGreen() / 255F), c),
                Math.lerp((a.getBlue() / 255F), (b.getBlue() / 255F), c),
                alpha
        );
    }
}
