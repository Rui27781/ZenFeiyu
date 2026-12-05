package shit.zen.render;

import net.minecraft.client.gui.GuiGraphics;

/**
 * Holds the {@link GuiGraphics} of the frame currently being drawn so the ported
 * master UI code (which passes its own {@code PoseStack} around) can reach the
 * 1.21.11 draw context without changing every call site.
 */
public final class GuiContext {
   private static GuiGraphics graphics;

   private GuiContext() {
   }

   public static void set(GuiGraphics guiGraphics) {
      graphics = guiGraphics;
   }

   public static GuiGraphics get() {
      return graphics;
   }

   public static boolean isReady() {
      return graphics != null;
   }
}
