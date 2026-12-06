package shit.zen.render;

import org.joml.Matrix4f;

/**
 * Placeholder for the master rounded-rect shader. 1.21.11 GUI drawing is deferred
 * through {@code GuiGraphics}, so the shader path is not available; callers get a
 * no-op object instead of a GL program.
 */
public class RoundedRectShader {
   public void drawTextured(Matrix4f matrix, float x1, float y1, float x2, float y2, float radius, float textureX, float textureY, float textureSize) {
   }

   public void draw(Matrix4f matrix, float x1, float y1, float x2, float y2, float radius, int color) {
   }
}
