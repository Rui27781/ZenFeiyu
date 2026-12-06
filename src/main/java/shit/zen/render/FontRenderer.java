package shit.zen.render;

import shit.zen.utils.renderer.text.CustomTextRenderer;
import net.minecraft.client.gui.GuiGraphics;
import java.awt.Color;

/**
 * Master ZenFeiyu {@code FontRenderer} API backed by the 1.21.11
 * {@link CustomTextRenderer} atlas fonts.
 */
public final class FontRenderer {
   private final String fontName;
   private final float size;
   private final CustomTextRenderer renderer;
   private final float baseSize;

   public FontRenderer(String fontName, float size, CustomTextRenderer renderer, float baseSize) {
      this.fontName = fontName;
      this.size = size;
      this.renderer = renderer;
      this.baseSize = baseSize;
   }

   public FontRenderer(String fontName, float size) {
      this(fontName, size, FontPresets.rendererFor(fontName), FontPresets.baseSizeFor(fontName));
   }

   public String getFontName() {
      return this.fontName;
   }

   public float getSize() {
      return this.size;
   }

   public CustomTextRenderer getRenderer() {
      return this.renderer;
   }

   public float getScale() {
      return this.size / this.baseSize;
   }

   public int getId() {
      return this.renderer == null ? 0 : System.identityHashCode(this.renderer);
   }

   public int getHeight() {
      return Math.round(this.size);
   }

   public FontRenderer withBold(boolean bold) {
      return this;
   }

   public FontRenderer withItalic(boolean italic) {
      return this;
   }

   public FontRenderer withColor(Object color) {
      return this;
   }

   public float getWidth(String text) {
      return this.renderer == null || text == null || text.isEmpty() ? 0.0F : this.renderer.getWidth(text, this.getScale());
   }

   public float getStringWidth(String text) {
      return this.getWidth(text);
   }

   public float getStringHeight(String text) {
      return this.size;
   }

   public Rectangle getBounds(String text) {
      return Rectangle.ofXYWH(0.0F, 0.0F, this.getWidth(text), this.size);
   }

   public short[] getGlyphCodes(String text) {
      return new short[0];
   }

   public Path getGlyphPath(short code) {
      return null;
   }

   public GlyphMetrics getMetrics() {
      return new GlyphMetrics(-this.size * 0.8F, this.size * 0.2F, this.size * 1.2F, this.size * 0.7F);
   }

   public void draw(GuiGraphics graphics, String text, float x, float y, int argb, boolean shadow) {
      if (this.renderer == null || graphics == null || text == null || text.isEmpty()) {
         return;
      }
      this.renderer.render(graphics, text, x, y, new Color(argb, true), shadow, this.getScale());
   }
}
