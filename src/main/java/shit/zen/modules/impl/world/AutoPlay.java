package shit.zen.modules.impl.world;

import shit.zen.modules.Category;
import shit.zen.modules.Module;
import shit.zen.settings.impl.NumberSetting;

/**
 * Placeholder for the ZenFeiyu auto-play module. Only the state the HUD reads is
 * implemented; the actual automation is still to be ported.
 */
public class AutoPlay extends Module {
   public static AutoPlay instance;

   public final NumberSetting delay = new NumberSetting("Delay", 3.0, 0.0, 30.0, 0.5);
   public long disconnectTime = -1L;
   public boolean pendingDisconnect = false;
   public long reconnectTime = -1L;

   public AutoPlay() {
      super("AutoPlay", Category.MISC);
      instance = this;
   }

   public NumberSetting getDelay() {
      return this.delay;
   }
}
