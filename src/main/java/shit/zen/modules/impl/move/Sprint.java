package shit.zen.modules.impl.move;

import shit.zen.events.api.EventTarget;
import shit.zen.events.api.types.EventType;
import shit.zen.events.impl.EventAttack;
import shit.zen.events.impl.EventSprint;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import shit.zen.modules.Category;
import shit.zen.modules.Module;
import shit.zen.modules.ModuleInfo;

@ModuleInfo(
   name = "Sprint",
   description = "Automatically sprints",
   category = Category.MOVEMENT
)
public class Sprint extends Module {
   private int sprintCooldown;

   @EventTarget
   public void onAttack(EventAttack event) {
      if (mc.player == null) {
         return;
      }

      if (event.getType() != EventType.PRE) {
         return;
      }

      this.sprintCooldown = 3;
      mc.options.keySprint.setDown(false);
      mc.player.setSprinting(false);
      if (mc.getConnection() != null) {
         mc.getConnection().send(new ServerboundPlayerCommandPacket(mc.player, ServerboundPlayerCommandPacket.Action.STOP_SPRINTING));
      }
   }

   @EventTarget
   public void onSprint(EventSprint event) {
      if (mc.player == null || mc.screen != null) {
         return;
      }

      if (this.sprintCooldown > 0) {
         this.sprintCooldown--;
         mc.options.keySprint.setDown(false);
         return;
      }

      mc.options.toggleSprint().set(false);
      mc.options.keySprint.setDown(true);
   }

   @Override
   public void onDisable() {
      boolean physicallyDown = com.mojang.blaze3d.platform.InputConstants.isKeyDown(
         mc.getWindow(), mc.options.keySprint.getKey().getValue()
      );
      mc.options.keySprint.setDown(physicallyDown);
   }
}