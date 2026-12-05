package shit.zen.settings.impl;

import shit.zen.settings.Setting;
import shit.zen.values.impl.FloatValue;

public class NumberSetting extends Setting<Number> {
   private final FloatValue value;

   public NumberSetting(FloatValue value) {
      super(value.getName());
      this.value = value;
      this.setVisibility(value::isVisible);
   }

   @Override
   public Number getValue() {
      return this.value.getCurrentValue();
   }

   @Override
   public void setValue(Number value) {
      this.value.setCurrentValue(value.floatValue());
   }

   public Number getMin() {
      return this.value.getMinValue();
   }

   public Number getMax() {
      return this.value.getMaxValue();
   }

   public Number getStep() {
      return this.value.getStep();
   }
}
