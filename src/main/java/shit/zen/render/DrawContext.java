package shit.zen.render;

import com.mojang.blaze3d.vertex.PoseStack;
import java.awt.Color;
import net.minecraft.client.gui.GuiGraphics;
import shit.zen.utils.RenderUtils;

/**
 * Master ZenFeiyu drawing context, implemented on top of the 1.21.11
 * {@link GuiGraphics} pipeline. Rounded rectangles, text and clipping map to the
 * primitives the port already uses; shader-only effects are approximated.
 */
public class DrawContext {
   private final GuiGraphics guiGraphics;
   private final PoseStack poseStack;
   private boolean scissor;

   public DrawContext(GuiGraphics guiGraphics) {
      this(guiGraphics, new PoseStack());
   }

   public DrawContext(GuiGraphics guiGraphics, PoseStack poseStack) {
      this.guiGraphics = guiGraphics;
      this.poseStack = poseStack == null ? new PoseStack() : poseStack;
   }

   public static RoundedRectShader getRoundedRectShader() {
      return null;
   }

   public GuiGraphics getGuiGraphics() {
      return this.guiGraphics;
   }

   public PoseStack getPoseStack() {
      return this.poseStack;
   }

   public void save() {
      if (this.guiGraphics != null) {
         this.guiGraphics.pose().pushMatrix();
      }
   }

   public void restore() {
      if (this.guiGraphics != null) {
         this.guiGraphics.pose().popMatrix();
      }
   }

   public void translate(float x, float y) {
      if (this.guiGraphics != null) {
         this.guiGraphics.pose().translate(x, y);
      }
   }

   public void scale(float scaleX, float scaleY) {
      if (this.guiGraphics != null) {
         this.guiGraphics.pose().scale(scaleX, scaleY);
      }
   }

   public void rotate(float degrees) {
      if (this.guiGraphics != null) {
         this.guiGraphics.pose().rotate((float)Math.toRadians(degrees));
      }
   }

   public void flush() {
   }

   public void clip(Rectangle rectangle) {
      this.clipRect(rectangle, true);
   }

   public void clipRect(Rectangle rectangle, boolean enable) {
      if (this.guiGraphics == null) {
         return;
      }
      if (!enable) {
         if (this.scissor) {
            this.guiGraphics.disableScissor();
            this.scissor = false;
         }
         return;
      }
      int x1 = Math.round(Math.min(rectangle.getX(), rectangle.getX() + rectangle.getWidth()));
      int y1 = Math.round(Math.min(rectangle.getY(), rectangle.getY() + rectangle.getHeight()));
      int x2 = Math.round(Math.max(rectangle.getX(), rectangle.getX() + rectangle.getWidth()));
      int y2 = Math.round(Math.max(rectangle.getY(), rectangle.getY() + rectangle.getHeight()));
      if (this.scissor) {
         this.guiGraphics.disableScissor();
      }
      this.guiGraphics.enableScissor(x1, y1, x2, y2);
      this.scissor = true;
   }

   public void clipRoundedRect(RoundedRectangle roundedRectangle, boolean enable) {
      this.clipRect(Rectangle.ofXYWH(roundedRectangle.x1, roundedRectangle.y1,
              roundedRectangle.getWidth(), roundedRectangle.getHeight()), enable);
   }

   public void drawRect(Rectangle rectangle, Paint paint) {
      this.drawRectXYWH(rectangle.getX(), rectangle.getY(), rectangle.getWidth(), rectangle.getHeight(), paint);
   }

   public void drawRectXYWH(float x, float y, float width, float height, Paint paint) {
      if (this.guiGraphics == null || paint == null) {
         return;
      }
      this.guiGraphics.fill((int)Math.floor(x), (int)Math.floor(y),
              (int)Math.ceil(x + width), (int)Math.ceil(y + height), paint.getColor());
   }

   public void drawRoundedRect(RoundedRectangle roundedRectangle, Paint paint) {
      if (this.guiGraphics == null || paint == null) {
         return;
      }
      float radius = Math.max(Math.max(roundedRectangle.topLeftRadius, roundedRectangle.topRightRadius),
              Math.max(roundedRectangle.bottomLeftRadius, roundedRectangle.bottomRightRadius));
      RenderUtils.drawRoundedRect(this.guiGraphics, roundedRectangle.x1, roundedRectangle.y1,
              roundedRectangle.getWidth(), roundedRectangle.getHeight(), radius, paint.getColor());
   }

   public void drawLine(float x1, float y1, float x2, float y2, Paint paint) {
      if (this.guiGraphics == null || paint == null) {
         return;
      }
      float width = Math.max(1.0F, paint.getStrokeWidth());
      if (Math.abs(x2 - x1) >= Math.abs(y2 - y1)) {
         this.guiGraphics.fill((int)Math.floor(Math.min(x1, x2)), (int)Math.floor(Math.min(y1, y2) - width / 2.0F),
                 (int)Math.ceil(Math.max(x1, x2)), (int)Math.ceil(Math.max(y1, y2) + width / 2.0F), paint.getColor());
      } else {
         this.guiGraphics.fill((int)Math.floor(Math.min(x1, x2) - width / 2.0F), (int)Math.floor(Math.min(y1, y2)),
                 (int)Math.ceil(Math.max(x1, x2) + width / 2.0F), (int)Math.ceil(Math.max(y1, y2)), paint.getColor());
      }
   }

   public void drawString(String text, float x, float y, FontRenderer fontRenderer, Paint paint) {
      if (fontRenderer == null || paint == null) {
         return;
      }
      fontRenderer.draw(this.guiGraphics, text, x, y, paint.getColor(), true);
   }

   public void drawArc(float x1, float y1, float x2, float y2, float startAngle, float sweepAngle, boolean unused, Paint paint) {
      // Approximation: fill the arc's bounding box vertically clipped by the sweep.
      float width = Math.abs(x2 - x1);
      float height = Math.abs(y2 - y1);
      float progress = Math.min(1.0F, Math.abs(sweepAngle) / 360.0F);
      this.drawRectXYWH(Math.min(x1, x2), Math.min(y1, y2), width, height * progress, paint);
   }

   public void drawPath(Path path, Paint paint) {
      if (path == null || paint == null || path.getSegments().isEmpty()) {
         return;
      }
      float lastX = 0.0F;
      float lastY = 0.0F;
      for (Path.PathSegment segment : path.getSegments()) {
         switch (segment.type) {
            case MOVE_TO -> {
               lastX = segment.coords[0];
               lastY = segment.coords[1];
            }
            case LINE_TO -> {
               this.drawLine(lastX, lastY, segment.coords[0], segment.coords[1], paint);
               lastX = segment.coords[0];
               lastY = segment.coords[1];
            }
            case RECT -> {
               if (segment.rect != null) {
                  this.drawRect(segment.rect, paint);
               }
            }
            case RRECT -> {
               if (segment.roundedRect != null) {
                  this.drawRoundedRect(segment.roundedRect, paint);
               }
            }
            default -> {
            }
         }
      }
   }

   public void drawTexture(Object texture, Rectangle srcRect, Rectangle dstRect, Paint paint) {
   }

   public void drawBlurredRoundedRect(RoundedRectangle roundedRectangle, float offsetX, float offsetY,
                                       float blurRadius, float spread, int color) {
      this.drawRoundedRect(roundedRectangle, new Paint().setColor(color));
   }

   public void drawBlur(float x, float y, float width, float height, float radius, Runnable runnable) {
      if (runnable != null) {
         runnable.run();
      }
   }
}
