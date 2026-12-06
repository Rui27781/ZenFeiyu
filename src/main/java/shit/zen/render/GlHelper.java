package shit.zen.render;

import java.awt.Color;

/**
 * Static drawing facade used by the ported ZenFeiyu HUD elements. The canvas is
 * refreshed every frame by {@link shit.zen.bridge.MasterEventBridge}.
 */
public final class GlHelper {
   private static DrawContext canvas;

   private GlHelper() {
   }

   public static DrawContext getCanvas() {
      return canvas;
   }

   public static void setCanvas(DrawContext drawContext) {
      canvas = drawContext;
   }

   public static float getStringWidth(String text, FontRenderer fontRenderer) {
      return fontRenderer == null ? 0.0F : fontRenderer.getWidth(text);
   }

   public static int getFontAscent(FontRenderer fontRenderer) {
      return fontRenderer == null ? 0 : Math.round(-fontRenderer.getMetrics().ascent());
   }

   public static float drawText(String text, float x, float y, FontRenderer fontRenderer, int color) {
      if (canvas == null || fontRenderer == null) {
         return 0.0F;
      }
      canvas.drawString(text, x, y, fontRenderer, new Paint().setColor(color));
      return fontRenderer.getWidth(text);
   }

   public static float drawTextFormatted(String text, float x, float y, FontRenderer fontRenderer, Paint paint, boolean keepColor) {
      if (canvas == null || fontRenderer == null) {
         return 0.0F;
      }
      canvas.drawString(text, x, y, fontRenderer, paint);
      return fontRenderer.getWidth(text);
   }

   public static float drawTextWithShadow(String text, float x, float y, FontRenderer fontRenderer, Paint paint) {
      return drawTextFormatted(text, x, y, fontRenderer, paint, false);
   }

   public static float drawTextShadowLegacy(String text, float x, float y, FontRenderer fontRenderer, int color) {
      if (canvas == null || fontRenderer == null) {
         return 0.0F;
      }
      canvas.drawString(text, x + 1.0F, y + 1.0F, fontRenderer,
              new Paint().setColor(new Color(0, 0, 0, 120).getRGB()));
      canvas.drawString(text, x, y, fontRenderer, new Paint().setColor(color));
      return fontRenderer.getWidth(text);
   }

   public static float drawTextCentered(float centerX, float centerY, String text, FontRenderer fontRenderer, Paint paint) {
      if (canvas == null || fontRenderer == null) {
         return 0.0F;
      }
      float width = fontRenderer.getWidth(text);
      canvas.drawString(text, centerX - width / 2.0F, centerY, fontRenderer, paint);
      return width;
   }

   public static void drawRoundedRect(float x, float y, float width, float height, float radius, Paint paint) {
      if (canvas != null) {
         canvas.drawRoundedRect(RoundedRectangle.ofXYWHR(x, y, width, height, radius), paint);
      }
   }

   public static void drawRect(float x, float y, float width, float height, Paint paint) {
      if (canvas != null) {
         canvas.drawRectXYWH(x, y, width, height, paint);
      }
   }

   public static void drawLine(float x1, float y1, float x2, float y2, float strokeWidth, int color) {
      if (canvas != null) {
         canvas.drawLine(x1, y1, x2, y2, new Paint().setColor(color).setStrokeWidth(strokeWidth));
      }
   }
}
