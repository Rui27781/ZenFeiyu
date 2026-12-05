package shit.mixin;

import shit.zen.ZenFeiyu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({ClientLevel.class})
public class MixinClientLevel {
   @Redirect(
      method = {"tickNonPassenger"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/Entity;tick()V"
      )
   )
   public void hookSkipTicks(Entity instance) {
      if (ZenFeiyu.skipTicks > 0 && instance == Minecraft.getInstance().player) {
         ZenFeiyu.skipTicks--;
         return;
      }

      if (!ZenFeiyu.skipTasks.isEmpty() && instance == Minecraft.getInstance().player) {
         Runnable task = ZenFeiyu.skipTasks.poll();
         if (task != null) {
            task.run();
         }
      } else {
         instance.tick();
      }
   }
}
