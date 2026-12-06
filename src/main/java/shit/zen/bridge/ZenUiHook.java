package shit.zen.bridge;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import shit.zen.render.ZenRoundedRect;

/** Flushes the master-style SDF rounded-rect renderer after the GUI batch. */
public final class ZenUiHook {
   @SubscribeEvent
   public void onRenderGuiPost(RenderGuiEvent.Post event) {
      ZenRoundedRect.flush();
   }
}
