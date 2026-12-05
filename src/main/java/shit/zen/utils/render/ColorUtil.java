package shit.zen.utils.render;

import java.awt.Color;

public final class ColorUtil {
   private ColorUtil() {
   }

   public static int fromRGB(int red, int green, int blue) {
      return 0xFF000000 | (red & 0xFF) << 16 | (green & 0xFF) << 8 | (blue & 0xFF);
   }

   public static int fromRGB(int red, int green, int blue, int alpha) {
      return (alpha & 0xFF) << 24 | (red & 0xFF) << 16 | (green & 0xFF) << 8 | (blue & 0xFF);
   }

   public static int fromARGB(int alpha, int red, int green, int blue) {
      return (alpha & 0xFF) << 24 | (red & 0xFF) << 16 | (green & 0xFF) << 8 | (blue & 0xFF);
   }

   public static int getAlpha(int color) {
      return color >>> 24;
   }

   public static int getRed(int color) {
      return color >> 16 & 0xFF;
   }

   public static int getGreen(int color) {
      return color >> 8 & 0xFF;
   }

   public static int getBlue(int color) {
      return color & 0xFF;
   }

   public static int withAlpha(int color, float alpha) {
      int a = Math.max(0, Math.min(255, (int)(alpha * 255.0F)));
      return a << 24 | color & 0xFFFFFF;
   }

   public static int withAlpha(int color, int alpha) {
      return (alpha & 0xFF) << 24 | color & 0xFFFFFF;
   }

   public static int interpolate(int first, int second, float progress) {
      float t = Math.max(0.0F, Math.min(1.0F, progress));
      int a = (int)(getAlpha(first) + (getAlpha(second) - getAlpha(first)) * t);
      int r = (int)(getRed(first) + (getRed(second) - getRed(first)) * t);
      int g = (int)(getGreen(first) + (getGreen(second) - getGreen(first)) * t);
      int b = (int)(getBlue(first) + (getBlue(second) - getBlue(first)) * t);
      return fromARGB(a, r, g, b);
   }

   public static int interpolateColor(int first, int second, double progress) {
      return interpolate(first, second, (float)progress);
   }

   public static Color toColor(int argb) {
      return new Color(argb, true);
   }

   public static int rainbow(int index, float saturation, float brightness, long speed) {
      float hue = (System.currentTimeMillis() % (long)(6000.0F / Math.max(0.1F, speed)) + index * 10L) % 3600L / 3600.0F;
      return Color.HSBtoRGB(hue, saturation, brightness);
   }

   public static int hsb(float hue, float saturation, float brightness) {
      return Color.HSBtoRGB(hue, saturation, brightness);
   }
}
