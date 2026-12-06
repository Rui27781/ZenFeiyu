package shit.zen.utils.render;

import shit.zen.render.GuiContext;
import shit.zen.render.StencilHelper;
import shit.zen.utils.RenderUtils;
import net.minecraft.client.gui.GuiGraphics;

/**
 * 1.21.11 backed implementations of the master ZenFeiyu RenderUtil calls used by
 * the ported ClickGui. The leading pose argument is kept for call-site parity and
 * ignored because drawing is routed through {@link GuiContext}.
 */
public final class RenderUtil {
   private RenderUtil() {
   }

   private static GuiGraphics begin() {
      if (StencilHelper.isWriting()) {
         return null;
      }
      return GuiContext.get();
   }

   public static void pushScissor(int x, int y, int width, int height) {
      shit.zen.render.DrawContext canvas = shit.zen.render.GlHelper.getCanvas();
      if (canvas != null) {
         canvas.getGuiGraphics().enableScissor(x, y, x + width, y + height);
      }
   }

   public static void popScissor() {
      shit.zen.render.DrawContext canvas = shit.zen.render.GlHelper.getCanvas();
      if (canvas != null) {
         canvas.getGuiGraphics().disableScissor();
      }
   }

   public static boolean isHovered(float x, float y, float width, float height, int mouseX, int mouseY) {
      return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
   }

   public static void drawFilledRect(Object pose, float x, float y, float width, float height, int color) {
      GuiGraphics graphics = begin();
      if (graphics == null || width <= 0.0F || height <= 0.0F) {
         return;
      }
      graphics.fill((int)Math.floor(x), (int)Math.floor(y), (int)Math.ceil(x + width), (int)Math.ceil(y + height), color);
   }

   public static void drawRoundedRect(Object pose, float x, float y, float width, float height, float radius, int color) {
      GuiGraphics graphics = begin();
      if (graphics == null || width <= 0.0F || height <= 0.0F) {
         return;
      }
      RenderUtils.drawRoundedRect(graphics, x, y, width, height, radius, color);
   }

   public static void drawRoundedRect(Object pose, float x, float y, float width, float height, float radius, float shadowSpread, int color) {
      drawShadow(pose, x - shadowSpread, y - shadowSpread, width + shadowSpread * 2.0F, height + shadowSpread * 2.0F, radius, color);
   }

   public static void drawShadow(Object pose, float x, float y, float width, float height, float radius, int color) {
      GuiGraphics graphics = begin();
      if (graphics == null || width <= 0.0F || height <= 0.0F) {
         return;
      }
      int layers = 12;
      int baseAlpha = color >>> 24;
      for (int i = layers; i >= 1; i--) {
         float t = i / (float)layers;
         float spread = 0.6F + t * 6.0F;
         int alpha = Math.max(1, (int)(baseAlpha * 0.10F * (1.0F - t) + baseAlpha * 0.02F));
         int shade = (alpha & 0xFF) << 24 | color & 0xFFFFFF;
         RenderUtils.drawRoundedRect(graphics, x - spread, y - spread + 1.0F, width + spread * 2.0F, height + spread * 2.0F, radius + spread, shade);
      }
      int coreAlpha = Math.max(1, (int)(baseAlpha * 0.35F));
      RenderUtils.drawRoundedRect(graphics, x - 0.5F, y - 0.5F, width + 1.0F, height + 1.0F, radius, (coreAlpha & 0xFF) << 24 | color & 0xFFFFFF);
   }

   public static void drawRoundedRectCorners(Object pose, float x, float y, float width, float height, float radius, boolean tl, boolean tr, boolean br, boolean bl, int color) {
      drawRoundedRect(pose, x, y, width, height, radius, color);
   }

   public static void drawBlurredRect(Object pose, float x, float y, float width, float height, float radius, float blurRadius, float alpha, int color) {
      int base = color == 0 ? 0xFF0C0E14 : color;
      int shaded = ((int)(Math.max(0.0F, Math.min(1.0F, alpha)) * 255.0F) << 24) | (base & 0xFFFFFF);
      drawRoundedRect(pose, x, y, width, height, radius, shaded);
   }

   public static void drawGradientH(Object pose, float x, float y, float width, float height, int from, int to) {
      GuiGraphics graphics = begin();
      if (graphics == null || width <= 0.0F || height <= 0.0F) {
         return;
      }
      int steps = 24;
      float stepWidth = width / steps;
      for (int i = 0; i < steps; i++) {
         int color = ColorUtil.interpolate(from, to, (i + 0.5F) / steps);
         graphics.fill((int)Math.floor(x + i * stepWidth), (int)Math.floor(y),
                 (int)Math.ceil(x + (i + 1) * stepWidth), (int)Math.ceil(y + height), color);
      }
   }

   public static void drawGradientV(Object pose, float x, float y, float width, float height, int from, int to) {
      GuiGraphics graphics = begin();
      if (graphics == null || width <= 0.0F || height <= 0.0F) {
         return;
      }
      graphics.fillGradient((int)Math.floor(x), (int)Math.floor(y), (int)Math.ceil(x + width), (int)Math.ceil(y + height), from, to);
   }
}
