package shit.zen.render;

/**
 * Stencil clipping used by the master ClickGui. 1.21.11 GUI drawing has no
 * stencil buffer access, so masking passes are skipped instead of painting their
 * solid-colour mask into the frame (which used to show up as white blocks).
 */
public final class StencilHelper {
   private static boolean writing;

   private StencilHelper() {
   }

   public static void beginWrite(boolean clear) {
      writing = true;
   }

   public static void beginRead(boolean invert) {
      writing = false;
   }

   public static void end() {
      writing = false;
   }

   public static boolean isWriting() {
      return writing;
   }
}
