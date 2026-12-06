package shit.zen.utils.game;

import shit.zen.ClientBase;

/** Minimal movement helpers used by the ported HUD elements. */
public final class MovementUtil extends ClientBase {
   private MovementUtil() {
   }

   /** Horizontal speed in blocks per second. */
   public static double getSpeedBps() {
      if (mc.player == null) {
         return 0.0;
      }
      double dx = mc.player.getX() - mc.player.xOld;
      double dz = mc.player.getZ() - mc.player.zOld;
      return Math.sqrt(dx * dx + dz * dz) * 20.0;
   }}
