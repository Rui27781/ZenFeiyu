package shit.zen.utils.animation;

import shit.zen.utils.math.Easing;
import shit.zen.utils.math.Easings;

/**
 * Debounced easing timer matching the master ZenFeiyu UI API
 * ({@code animate / tick / getValueF / isDone}).
 */
public class SmoothAnimationTimer {
   private double value;
   private double target;
   private double speed = 0.2;
   private Easing easing = Easings.EASE_OUT_POW2;

   public SmoothAnimationTimer() {
      this(0.0);
   }

   public SmoothAnimationTimer(double start) {
      this.value = start;
      this.target = start;
   }

   public void animate(double target, double speed, Easing easing) {
      this.target = target;
      this.speed = speed;
      if (easing != null) {
         this.easing = easing;
      }
   }

   public void tick() {
      double delta = this.target - this.value;
      if (Math.abs(delta) < 1.0E-4) {
         this.value = this.target;
         return;
      }
      this.value += delta * Math.min(1.0, Math.max(0.0, this.speed));
   }

   public void setValue(double value) {
      this.value = value;
      this.target = value;
   }

   public void setFromValue(double value) {
      this.value = value;
   }

   public void setCurrentValue(double value) {
      this.value = value;
      this.target = value;
   }

   public double getValue() {
      return this.value;
   }

   public float getValueF() {
      return (float)this.value;
   }

   public double getTarget() {
      return this.target;
   }

   public boolean isDone() {
      return Math.abs(this.target - this.value) < 1.0E-4;
   }
}
