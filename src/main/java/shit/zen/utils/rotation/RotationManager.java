package shit.zen.utils.rotation;

import shit.zen.ZenFeiyu;
import shit.zen.events.api.EventTarget;
import shit.zen.events.api.types.EventType;
import shit.zen.events.impl.EventAttackYaw;
import shit.zen.events.impl.EventFallFlying;
import shit.zen.events.impl.EventJump;
import shit.zen.events.impl.EventMotion;
import shit.zen.events.impl.EventMoveInput;
import shit.zen.events.impl.EventPositionItem;
import shit.zen.events.impl.EventRayTrace;
import shit.zen.events.impl.EventRespawn;
import shit.zen.events.impl.EventRotationAnimation;
import shit.zen.events.impl.EventRunTicks;
import shit.zen.events.impl.EventStrafe;
import shit.zen.events.impl.EventUseItemRayTrace;
import shit.zen.modules.impl.combat.AimAssist;
import shit.zen.modules.impl.combat.AttackCrystal;
import shit.zen.modules.impl.combat.Aura;
import shit.zen.modules.impl.combat.AutoThrow;
import shit.zen.modules.impl.misc.Helper;
import shit.zen.modules.impl.move.AutoMLG;
import shit.zen.modules.impl.move.LongJump;
import shit.zen.modules.impl.move.Scaffold;
import shit.zen.utils.MoveUtils;
import shit.zen.utils.Vector2f;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.PosRot;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;

public class RotationManager {
   private static final Minecraft mc = Minecraft.getInstance();
   public static Vector2f rotations;
   public static Vector2f lastRotations;
   public static Vector2f animationRotation;
   public static Vector2f lastAnimationRotation;
   public static boolean active = false;

   public static void setRotations(Vector2f rotations) {
      RotationManager.rotations = rotations;
   }

   @EventTarget
   public void onRespawn(EventRespawn e) {
      lastRotations = null;
      rotations = null;
   }

   @EventTarget(4)
   public void updateGlobalYaw(EventRunTicks e) {
      if (e.getType() == EventType.PRE && mc.player != null) {
         Aura aura = (Aura)ZenFeiyu.getInstance().getModuleManager().getModule(Aura.class);
         Scaffold scaffold = (Scaffold)ZenFeiyu.getInstance().getModuleManager().getModule(Scaffold.class);
         AttackCrystal attackCrystal = (AttackCrystal)ZenFeiyu.getInstance().getModuleManager().getModule(AttackCrystal.class);
         AutoMLG autoMLG = (AutoMLG)ZenFeiyu.getInstance().getModuleManager().getModule(AutoMLG.class);
         AimAssist aimAssist = (AimAssist)ZenFeiyu.getInstance().getModuleManager().getModule(AimAssist.class);
         LongJump longJump = (LongJump)ZenFeiyu.getInstance().getModuleManager().getModule(LongJump.class);
         AutoThrow autoThrow = (AutoThrow)ZenFeiyu.getInstance().getModuleManager().getModule(AutoThrow.class);
         Helper helper = (Helper)ZenFeiyu.getInstance().getModuleManager().getModule(Helper.class);
         active = true;
         if (autoMLG.isEnabled() && autoMLG.rots != null) {
            setRotations(new Vector2f(autoMLG.rots.x, autoMLG.rots.y));
         } else if (longJump.isEnabled() && LongJump.rotation != null) {
            setRotations(LongJump.rotation.toVec2f());
         } else if (attackCrystal.isEnabled() && AttackCrystal.rotations != null) {
            setRotations(new Vector2f(AttackCrystal.rotations.x, AttackCrystal.rotations.y));
         } else if (scaffold.isEnabled() && scaffold.rots != null) {
            setRotations(new Vector2f(scaffold.rots.x, scaffold.rots.y));
         } else if (helper.isEnabled() && helper.rotation != null) {
            setRotations(new Vector2f(helper.rotation.x, helper.rotation.y));
         } else if (autoThrow.isEnabled() && autoThrow.rotation != null) {
            setRotations(new Vector2f(autoThrow.rotation.getX(), autoThrow.rotation.getY()));
         } else if (aura.isEnabled() && Aura.target != null && Aura.rotation != null) {
            setRotations(new Vector2f(Aura.rotation.x, Aura.rotation.y));
         } else if (!aimAssist.isEnabled() || !aimAssist.working) {
            active = false;
         } else if (aimAssist.slientaim) {
            setRotations(new Vector2f(aimAssist.targetRotation.x, aimAssist.targetRotation.y));
         }
      }
   }

   @EventTarget
   public void onAnimation(EventRotationAnimation e) {
      if (animationRotation != null && lastAnimationRotation != null) {
         e.setYaw(animationRotation.x);
         e.setLastYaw(lastAnimationRotation.x);
         e.setPitch(animationRotation.y);
         e.setLastPitch(lastAnimationRotation.y);
      }
   }

   @EventTarget(4)
   public void onPre(EventMotion e) {
      if (e.getType() == EventType.PRE) {
         if (rotations == null || lastRotations == null) {
            rotations = lastRotations = new Vector2f(mc.player.getYRot(), mc.player.getXRot());
         }

         lastAnimationRotation = animationRotation;
         float yaw = rotations.x;
         float pitch = rotations.y;
         if (!Float.isNaN(yaw) && !Float.isNaN(pitch) && active) {
            e.setYaw(yaw);
            e.setPitch(pitch);
         }

            animationRotation = new Vector2f(e.getYaw(), e.getPitch());

         lastRotations = new Vector2f(e.getYaw(), e.getPitch());
      }
   }

   @EventTarget
   public void onMove(EventMoveInput event) {
      if (active && rotations != null) {
         float yaw = rotations.x;
         MoveUtils.fixMovement(event, yaw);
      }
   }

   @EventTarget
   public void onMove(EventRayTrace event) {
      if (rotations != null && event.entity == mc.player && active) {
         event.setYaw(rotations.x);
         event.setPitch(rotations.y);
      }
   }

   @EventTarget
   public void onItemRayTrace(EventUseItemRayTrace event) {
      if (rotations != null && active) {
         event.setYaw(rotations.x);
         event.setPitch(rotations.y);
      }
   }

   @EventTarget
   public void onStrafe(EventStrafe event) {
      if (active && rotations != null) {
         event.setYaw(rotations.x);
      }
   }

   @EventTarget
   public void onJump(EventJump event) {
      if (active && rotations != null) {
         event.setYaw(rotations.x);
      }
   }

   @EventTarget(0)
   public void onPositionItem(EventPositionItem e) {
      if (!active || rotations == null) {
         return;
      }

      if (e.getPacket() instanceof PosRot packet) {
         e.setPacket(
            new PosRot(packet.getX(0.0), packet.getY(0.0), packet.getZ(0.0), rotations.getX(), rotations.getY(), packet.isOnGround(), packet.horizontalCollision())
         );
      } else if (e.getPacket() instanceof ServerboundUseItemPacket useItem) {
         e.setPacket(new ServerboundUseItemPacket(useItem.getHand(), useItem.getSequence(), rotations.getX(), rotations.getY()));
      }
   }

   @EventTarget
   public void onFallFlying(EventFallFlying e) {
      if (rotations != null) {
         e.setPitch(rotations.y);
      }
   }

   @EventTarget
   public void onAttack(EventAttackYaw e) {
      if (rotations != null) {
         e.setYaw(rotations.x);
      }
   }
}
