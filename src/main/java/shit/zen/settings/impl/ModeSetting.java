package shit.zen.settings.impl;

import shit.zen.settings.Setting;
import shit.zen.values.impl.ModeValue;

public class ModeSetting extends Setting<String> {
   private final ModeValue value;
   private final String[] modes;
   private int internal;

   public ModeSetting(ModeValue value) {
      super(value.getName());
      this.value = value;
      this.modes = value.getValues();
      this.internal = value.getCurrentValue();
      this.setVisibility(value::isVisible);
   }

   public ModeSetting(String name, String... modes) {
      super(name);
      this.value = null;
      this.modes = modes == null ? new String[0] : modes;
      this.internal = 0;
   }

   public ModeSetting withDefault(String mode) {
      this.setValue(mode);
      return this;
   }

   @Override
   public String getValue() {
      if (this.value != null) {
         return this.value.getCurrentMode();
      }
      return this.modes.length == 0 ? "" : this.modes[Math.max(0, Math.min(this.internal, this.modes.length - 1))];
   }

   @Override
   public void setValue(String mode) {
      if (this.modes == null) {
         return;
      }
      for (int i = 0; i < this.modes.length; i++) {
         if (this.modes[i] != null && this.modes[i].equals(mode)) {
            this.internal = i;
            if (this.value != null) {
               this.value.setCurrentValue(i);
            }
            return;
         }
      }
   }

   public String[] getModes() {
      return this.value != null ? this.value.getValues() : this.modes;
   }

   public boolean is(String mode) {
      return this.getValue() != null && this.getValue().equals(mode);
   }

   public void cycle() {
      String[] available = this.getModes();
      if (available.length == 0) {
         return;
      }
      int next = (this.value != null ? this.value.getCurrentValue() : this.internal) + 1;
      next %= available.length;
      this.internal = next;
      if (this.value != null) {
         this.value.setCurrentValue(next);
      }
   }
}
