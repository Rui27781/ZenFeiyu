package shit.zen.bridge;

import shit.zen.event.EventBus;
import shit.zen.event.impl.GameTickEvent;
import shit.zen.event.impl.KeyEvent;
import shit.zen.event.impl.MotionEvent;
import shit.zen.event.impl.PacketEvent;
import shit.zen.event.impl.PostMotionEvent;
import shit.zen.event.impl.PreMotionEvent;
import shit.zen.event.impl.PreTickEvent;
import shit.zen.event.impl.Render2DEvent;
import shit.zen.event.impl.SlowdownEvent;
import shit.zen.event.impl.SprintEvent;
import shit.zen.event.impl.TickEvent;
import shit.zen.events.api.EventTarget;
import shit.zen.events.api.types.EventType;
import shit.zen.events.impl.EventKey;
import shit.zen.events.impl.EventMotion;
import shit.zen.events.impl.EventPacket;
import shit.zen.events.impl.EventRender2D;
import shit.zen.events.impl.EventRunTicks;
import shit.zen.events.impl.EventSlowdown;
import shit.zen.events.impl.EventSprint;
import shit.zen.events.impl.EventUpdate;

/**
 * Forwards the Naven event stream (fired by the 1.21.11 mixins) onto the master
 * ZenFeiyu {@link EventBus} so ported master modules can keep using their own
 * {@code shit.zen.event.impl.*} event types without touching the mixin layer.
 */
public final class MasterEventBridge {
   private final EventBus bus;

   public MasterEventBridge(EventBus bus) {
      this.bus = bus;
   }

   @EventTarget
   public void onUpdate(EventUpdate event) {
      this.bus.call(new TickEvent());
   }

   @EventTarget
   public void onRunTicks(EventRunTicks event) {
      if (event.getType() == EventType.PRE) {
         this.bus.call(new PreTickEvent());
      } else {
         this.bus.call(new GameTickEvent());
      }
   }

   @EventTarget
   public void onMotion(EventMotion event) {
      boolean pre = event.getType() == EventType.PRE;
      if (pre) {
         shit.zen.event.impl.RotationEvent rotation =
                 new shit.zen.event.impl.RotationEvent(event.getYaw(), event.getPitch());
         this.bus.call(rotation);
         event.setYaw(rotation.getYaw());
         event.setPitch(rotation.getPitch());
      }
      this.bus.call(new MotionEvent(pre, event.getX(), event.getY(), event.getZ(),
              event.getYaw(), event.getPitch(), event.isOnGround()));
      this.bus.call(pre ? new PreMotionEvent() : new PostMotionEvent());
   }

   @EventTarget
   public void onRender2D(EventRender2D event) {
      shit.zen.render.DrawContext drawContext =
              new shit.zen.render.DrawContext(event.getGuiGraphics(), event.getStack());
      shit.zen.render.GlHelper.setCanvas(drawContext);
      this.bus.call(new Render2DEvent(event.getStack(), event.getGuiGraphics(), 1.0F));
      this.bus.call(new shit.zen.event.impl.GlRenderEvent(event.getGuiGraphics(), event.getStack(), drawContext));
   }

   @EventTarget
   public void onKey(EventKey event) {
      this.bus.call(new KeyEvent(event.getKey(), event.isState()));
   }

   @EventTarget
   public void onSlowdown(EventSlowdown event) {
      SlowdownEvent forwarded = new SlowdownEvent(event.isSlowdown());
      this.bus.call(forwarded);
      event.setSlowdown(forwarded.isSlowDown());
   }

   @EventTarget
   public void onSprint(EventSprint event) {
      this.bus.call(new SprintEvent());
   }

   @EventTarget
   public void onPacket(EventPacket event) {
      boolean incoming = event.getType() == EventType.RECEIVE;
      this.bus.call(new PacketEvent(event.getPacket(), incoming));
      if (!incoming) {
         this.bus.call(new shit.zen.event.impl.PacketSendEvent(event.getPacket()));
      }
   }
}
