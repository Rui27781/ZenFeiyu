package shit.zen.settings.impl;

import shit.zen.settings.Setting;
import shit.zen.values.impl.FloatValue;

public class NumberSetting extends Setting<Number> {
   private final FloatValue value;
   private Number internal;
   private final Number min;
   private final Number max;
   private final Number step;

   public NumberSetting(FloatValue value) {
      super(value.getName());
      this.value = value;
      this.internal = value.getCurrentValue();
      this.min = value.getMinValue();
      this.max = value.getMaxValue();
      this.step = value.getStep();
      this.setVisibility(value::isVisible);
   }

   public NumberSetting(String name, Number value, Number min, Number max, Number step, shit.zen.settings.SettingVisibility visibility) {
      this(name, value, min, max, step);
      this.setVisibility(visibility);
   }

   public NumberSetting(String name, Number value, Number min, Number max, Number step) {
      super(name);
      this.value = null;
      this.internal = value;
      this.min = min;
      this.max = max;
      this.step = step;
   }

   @Override
   public Number getValue() {
      return this.value != null ? this.value.getCurrentValue() : this.internal;
   }

   @Override
   public void setValue(Number value) {
      this.internal = value;
      if (this.value != null) {
         this.value.setCurrentValue(value.floatValue());
      }
   }

   public Number getMin() {
      return this.min;
   }

   public Number getMax() {
      return this.max;
   }

   public Number getStep() {
      return this.step;
   }
}
