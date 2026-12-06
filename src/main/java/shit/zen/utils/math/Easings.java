package shit.zen.utils.math;

public final class Easings {
   public static final Easing LINEAR = t -> t;
   public static final Easing EASE_OUT_POW2 = t -> 1.0 - Math.pow(1.0 - t, 2.0);
   public static final Easing EASE_OUT_POW3 = t -> 1.0 - Math.pow(1.0 - t, 3.0);
   public static final Easing EASE_IN_POW3 = t -> t * t * t;
   public static final Easing EASE_OUT_SINE = t -> Math.sin(t * Math.PI / 2.0);
   public static final Easing EASE_IN_OUT = t -> t < 0.5 ? 2.0 * t * t : 1.0 - Math.pow(-2.0 * t + 2.0, 2.0) / 2.0;
   public static final Easing BACK_OUT = t -> {
      double c1 = 1.70158;
      double c3 = c1 + 1.0;
      return 1.0 + c3 * Math.pow(t - 1.0, 3.0) + c1 * Math.pow(t - 1.0, 2.0);
   };

   private Easings() {
   }
}
