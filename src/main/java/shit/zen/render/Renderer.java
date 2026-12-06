package shit.zen.render;

import java.util.function.Consumer;

/**
 * Static entry points the master ZenFeiyu HUD uses to run drawing callbacks.
 * 1.21.11 HUD drawing goes through the per-frame {@link DrawContext} exposed by
 * {@link GlHelper}.
 */
public final class Renderer {
   private Renderer() {
   }

   public static void renderConsumer(Consumer<DrawContext> consumer) {
      DrawContext canvas = GlHelper.getCanvas();
      if (canvas != null && consumer != null) {
         consumer.accept(canvas);
      }
   }
}
