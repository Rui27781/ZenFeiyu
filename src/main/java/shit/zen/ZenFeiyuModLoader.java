package shit.zen;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(value = "naven", dist = Dist.CLIENT)
public class ZenFeiyuModLoader {
   public ZenFeiyuModLoader(IEventBus modEventBus, Dist dist) {
      ZenFeiyuClientSetup.init(modEventBus);
   }
}
