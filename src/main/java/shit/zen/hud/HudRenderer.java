package shit.zen.hud;

import shit.zen.ZenFeiyu;
import shit.zen.event.EventBus;
import shit.zen.event.EventTarget;
import shit.zen.event.impl.GlRenderEvent;
import shit.zen.event.impl.Render2DEvent;
import shit.zen.modules.Module;

/** Dispatches the master {@link HudElement} render passes every frame. */
public final class HudRenderer {
   @EventTarget
   public void onRender2D(Render2DEvent event) {
      for (Module module : ZenFeiyu.getInstance().getModuleManager().getModules()) {
         if (module instanceof HudElement hud && hud.isEnabled()) {
            hud.onRender2D(event, hud.getX(), hud.getY());
         }
      }
   }

   @EventTarget
   public void onGlRender(GlRenderEvent event) {
      for (Module module : ZenFeiyu.getInstance().getModuleManager().getModules()) {
         if (module instanceof HudElement hud && hud.isEnabled()) {
            hud.onGlRender(event, hud.getX(), hud.getY());
         }
      }
   }
}
