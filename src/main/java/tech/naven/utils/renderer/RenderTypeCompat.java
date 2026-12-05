package tech.naven.utils.renderer;

import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;

/** Render types removed from the vanilla surface in 1.21.11, rebuilt from pipelines. */
public final class RenderTypeCompat {
   public static final RenderType DEBUG_QUADS = RenderType.create(
      "hey_debug_quads", RenderSetup.builder(RenderPipelines.DEBUG_QUADS).createRenderSetup());
   public static final RenderType DEBUG_TRIANGLE_FAN = RenderType.create(
      "hey_debug_triangle_fan", RenderSetup.builder(RenderPipelines.DEBUG_TRIANGLE_FAN).createRenderSetup());

   private RenderTypeCompat() {
   }
}
