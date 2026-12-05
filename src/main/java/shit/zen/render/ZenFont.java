package shit.zen.render;

import shit.zen.utils.renderer.text.CustomTextRenderer;
import net.minecraft.client.gui.GuiGraphics;
import java.awt.Color;

/**
 * Adapter that gives a {@link CustomTextRenderer} the API the master ZenFeiyu
 * {@code CustomFont} exposed ({@code drawString(pose, ...)}, {@code getStringWidth},
 * {@code getFontHeight}); the pose argument is ignored because 1.21.11 GUI draws
 * through {@link GuiContext}.
 */
public class ZenFont {
   private final CustomTextRenderer renderer;
   private final float size;
   private final float scale;

   public ZenFont(CustomTextRenderer renderer, float size) {
      this(renderer, size, 32.0F);
   }

   public ZenFont(CustomTextRenderer renderer, float size, float baseHeight) {
      this.renderer = renderer;
      this.size = size;
      this.scale = size / baseHeight;
   }

   public void drawString(Object pose, String text, float x, float y, int color) {
      GuiGraphics graphics = GuiContext.get();
      if (graphics == null || this.renderer == null || text == null) {
         return;
      }
      this.renderer.render(graphics, text, x, y, new Color(color, true), true, this.scale);
   }

   public void drawString(Object pose, String text, float x, float y, int color, boolean shadow) {
      GuiGraphics graphics = GuiContext.get();
      if (graphics == null || this.renderer == null || text == null) {
         return;
      }
      this.renderer.render(graphics, text, x, y, new Color(color, true), shadow, this.scale);
   }

   public void drawStringCentered(Object pose, String text, float centerX, float y, int color) {
      this.drawString(pose, text, centerX - this.getStringWidth(text) / 2.0F, y, color);
   }

   public float getStringWidth(String text) {
      return this.renderer == null ? 0.0F : this.renderer.getWidth(text, this.scale);
   }

   public float getFontHeight() {
      return this.renderer == null ? 0.0F : (float)this.renderer.getHeight(false, this.scale);
   }

   public float getSize() {
      return this.size;
   }
}
