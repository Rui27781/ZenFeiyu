package shit.zen.settings.impl;

import shit.zen.settings.Setting;
import shit.zen.values.impl.ModeValue;
import java.util.Arrays;
import java.util.List;

public class ModeSetting extends Setting<String> {
   private final ModeValue value;

   public ModeSetting(ModeValue value) {
      super(value.getName());
      this.value = value;
      this.setVisibility(value::isVisible);
   }

   @Override
   public String getValue() {
      return this.value.getCurrentMode();
   }

   @Override
   public void setValue(String value) {
      String[] modes = this.value.getValues();
      for (int i = 0; i < modes.length; i++) {
         if (modes[i].equals(value)) {
            this.value.setCurrentValue(i);
            return;
         }
      }
   }

   public List<String> getModes() {
      return Arrays.asList(this.value.getValues());
   }

   public boolean is(String mode) {
      return this.value.isCurrentMode(mode);
   }

   public void cycle() {
      String[] modes = this.value.getValues();
      if (modes.length == 0) {
         return;
      }
      this.value.setCurrentValue((this.value.getCurrentValue() + 1) % modes.length);
   }
}
