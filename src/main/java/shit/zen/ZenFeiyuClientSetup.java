package shit.zen;

import shit.zen.modules.impl.render.EspRenderTypes;
import shit.zen.modules.impl.render.Render3DUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ConfigureMainRenderTargetEvent;

public final class ZenFeiyuClientSetup {
   private ZenFeiyuClientSetup() {
   }

   public static void init(IEventBus modEventBus) {
      modEventBus.addListener(ZenFeiyuClientSetup::onConfigureMainRenderTarget);
      modEventBus.addListener(EspRenderTypes::registerPipelines);
      Render3DUtils.register();
   }

   private static void onConfigureMainRenderTarget(ConfigureMainRenderTargetEvent event) {
      event.enableStencil();
   }
}
