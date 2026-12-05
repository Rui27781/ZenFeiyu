package shit.zen.modules.impl.render;

import shit.zen.events.api.EventTarget;
import shit.zen.events.api.types.EventType;
import shit.zen.events.impl.EventRenderScoreboard;
import shit.zen.events.impl.EventRenderTabOverlay;
import shit.zen.modules.Category;
import shit.zen.modules.Module;
import shit.zen.modules.ModuleInfo;
import shit.zen.utils.TextReplacer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

@ModuleInfo(
   name = "ServerNameSpoof",
   description = "Spoof the server name",
   category = Category.RENDER
)
public class ScoreboardSpoof extends Module {
   public static final String SERVER_NAME = "布吉岛";
   private static final String SERVER_SPOOF_TEXT = "§d§l吉吉岛";
   private static final String SERVER_SPOOF_PLAIN = "吉吉岛";

   @Override
   public void onEnable() {
      TextReplacer.setServer(SERVER_NAME, SERVER_SPOOF_PLAIN, SERVER_SPOOF_TEXT);
   }

   @Override
   public void onDisable() {
      TextReplacer.setServer(null, null, null);
   }

   @EventTarget
   public void onRenderScoreboard(EventRenderScoreboard e) {
      String string = e.getComponent().getString();
      if (string.contains(SERVER_NAME)) {
         MutableComponent textComponent = Component.literal(SERVER_SPOOF_TEXT);
         textComponent.setStyle(e.getComponent().getStyle());
         e.setComponent(textComponent);
      }
   }

   @EventTarget
   public void onRenderTab(EventRenderTabOverlay e) {
      String string = e.getComponent().getString();
      if (string.contains(SERVER_NAME)) {
         if (e.getType() == EventType.HEADER) {
            e.setComponent(Component.literal(SERVER_SPOOF_TEXT));
         } else if (e.getType() == EventType.FOOTER) {
            e.setComponent(Component.literal(""));
         }
      }
   }
}
