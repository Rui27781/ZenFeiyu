package shit.zen.utils.render;

import shit.zen.render.GuiContext;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Drawing helpers with the master ZenFeiyu signature ({@code PoseStack} first
 * argument). The pose argument is ignored: 1.21.11 GUI drawing goes through the
 * {@link GuiContext} graphics and its {@code Matrix3x2fStack}.
 */
public final class RenderHelper {
   private RenderHelper() {
   }

   public static void pushScaleAround(Object pose, float centerX, float centerY, float scale) {
      GuiGraphics graphics = GuiContext.get();
      if (graphics == null) {
         return;
      }
      graphics.pose().pushMatrix();
      graphics.pose().translate(centerX, centerY);
      graphics.pose().scale(scale, scale);
      graphics.pose().translate(-centerX, -centerY);
   }

   public static void pushRotateAround(Object pose, float centerX, float centerY, float degrees) {
      GuiGraphics graphics = GuiContext.get();
      if (graphics == null) {
         return;
      }
      graphics.pose().pushMatrix();
      graphics.pose().translate(centerX, centerY);
      graphics.pose().rotate((float)Math.toRadians(degrees));
      graphics.pose().translate(-centerX, -centerY);
   }

   public static void popPose(Object pose) {
      GuiGraphics graphics = GuiContext.get();
      if (graphics != null) {
         graphics.pose().popMatrix();
      }
   }
}
