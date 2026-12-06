package shit.zen.modules.impl.render;

import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.Vec3;

/**
 * Data placeholder for the ZenFeiyu projectile tracker. The projectile
 * prediction module itself has not been ported yet, so the map stays empty and
 * the HUD alert simply never triggers.
 */
public class Projectiles {
   public static final ConcurrentHashMap<Integer, ProjectileEntry> projectileMap = new ConcurrentHashMap<>();

   public static final class ProjectileEntry {
      private final String name;
      private final double flightTime;
      private final double distance;
      private final long timestamp;
      private final Item item;
      private final Vec3 velocity;

      public ProjectileEntry(String name, double flightTime, double distance, long timestamp, Item item, Vec3 velocity) {
         this.name = name;
         this.flightTime = flightTime;
         this.distance = distance;
         this.timestamp = timestamp;
         this.item = item;
         this.velocity = velocity == null ? Vec3.ZERO : velocity;
      }

      public String getName() {
         return this.name;
      }

      public double getFlightTime() {
         return this.flightTime;
      }

      public double getDistance() {
         return this.distance;
      }

      public long getTimestamp() {
         return this.timestamp;
      }

      public Item getItem() {
         return this.item;
      }

      public Vec3 getVelocity() {
         return this.velocity;
      }

      public double getX() {
         return this.velocity.x;
      }

      public double getY() {
         return this.velocity.y;
      }

      public double getZ() {
         return this.velocity.z;
      }
   }
}
