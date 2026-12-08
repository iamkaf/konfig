package com.iamkaf.konfig.impl.v1.client;

import org.jetbrains.annotations.ApiStatus;

/** Clamps that return {@code max} when {@code min > max}, as Minecraft's removed {@code Mth.clamp} did. */
@ApiStatus.Internal
public final class KonfigMath {
    private KonfigMath() {
    }

    public static int clamp(int value, int min, int max) {
        return Math.min(Math.max(value, min), max);
    }

    public static double clamp(double value, double min, double max) {
        return Math.min(Math.max(value, min), max);
    }
}
