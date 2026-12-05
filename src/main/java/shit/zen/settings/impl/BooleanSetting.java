package shit.zen.settings.impl;

import shit.zen.settings.Setting;
import shit.zen.values.impl.BooleanValue;

public class BooleanSetting extends Setting<Boolean> {
   private final BooleanValue value;

   public BooleanSetting(BooleanValue value) {
      super(value.getName());
      this.value = value;
      this.setVisibility(value::isVisible);
   }

   @Override
   public Boolean getValue() {
      return this.value.getCurrentValue();
   }

   @Override
   public void setValue(Boolean value) {
      this.value.setCurrentValue(Boolean.TRUE.equals(value));
   }
}
