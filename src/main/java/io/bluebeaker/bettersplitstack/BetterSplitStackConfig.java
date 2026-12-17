package io.bluebeaker.bettersplitstack;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

final class BetterSplitStackConfig {
    static boolean enabled;
    static int scale, minSize, maxSize, delay;
    static int fgColor, bgColor, borderColor;

    static void load(File file) {
        Configuration config = new Configuration(file);
        config.load();
        enabled = config.getBoolean("enabled", "client", true, "Enable precise stack splitting.");
        scale = config.getInt("scale", "client", 2, 1, Integer.MAX_VALUE, "Slider pixels per item.");
        minSize = config.getInt("minSize", "client", 24, 1, Integer.MAX_VALUE, "Minimum slider width.");
        maxSize = config.getInt("maxSize", "client", 256, 1, Integer.MAX_VALUE, "Maximum slider width.");
        delay = config.getInt("delay", "client", 100, 1, Integer.MAX_VALUE, "Delay before dragging, in milliseconds.");
        fgColor = color(config, "fgColor", 0xFF00B000);
        bgColor = color(config, "bgColor", 0xFF202020);
        borderColor = color(config, "borderColor", 0xFF000000);
        if (config.hasChanged()) config.save();
    }

    private static int color(Configuration config, String name, int argb) {
        String category = "client.colors." + name;
        int alpha = config.getInt("alpha", category, argb >>> 24, 0, 255, "");
        int red = config.getInt("red", category, argb >> 16 & 255, 0, 255, "");
        int green = config.getInt("green", category, argb >> 8 & 255, 0, 255, "");
        int blue = config.getInt("blue", category, argb & 255, 0, 255, "");
        return alpha << 24 | red << 16 | green << 8 | blue;
    }
}
