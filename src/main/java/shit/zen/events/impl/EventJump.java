package shit.zen.events.impl;

import shit.zen.events.api.events.Event;

public class EventJump implements Event {
   private float yaw;

   public void setYaw(float yaw) {
      this.yaw = yaw;
   }

   public float getYaw() {
      return this.yaw;
   }

   public EventJump(float yaw) {
      this.yaw = yaw;
   }
}
