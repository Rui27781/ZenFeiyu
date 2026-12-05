package shit.zen.settings.impl;

import shit.zen.settings.Setting;
import shit.zen.values.impl.BooleanValue;

public class BooleanSetting extends Setting<Boolean> {
   private final BooleanValue value;
   private boolean internal;

   public BooleanSetting(BooleanValue value) {
      super(value.getName());
      this.value = value;
      this.internal = value.getCurrentValue();
      this.setVisibility(value::isVisible);
   }

   public BooleanSetting(String name, boolean value) {
      super(name);
      this.value = null;
      this.internal = value;
   }

   @Override
   public Boolean getValue() {
      return this.value != null ? this.value.getCurrentValue() : this.internal;
   }

   @Override
   public void setValue(Boolean value) {
      boolean next = Boolean.TRUE.equals(value);
      this.internal = next;
      if (this.value != null) {
         this.value.setCurrentValue(next);
      }
   }
}
