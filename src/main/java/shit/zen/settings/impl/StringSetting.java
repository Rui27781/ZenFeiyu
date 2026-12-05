package shit.zen.settings.impl;

import shit.zen.settings.Setting;
import shit.zen.values.impl.StringValue;

public class StringSetting extends Setting<String> {
   private final StringValue value;
   private int maxLength = 64;

   public StringSetting(StringValue value) {
      super(value.getName());
      this.value = value;
      this.setVisibility(value::isVisible);
   }

   public StringSetting maxLength(int maxLength) {
      this.maxLength = maxLength;
      return this;
   }

   public int getMaxLength() {
      return this.maxLength;
   }

   @Override
   public String getValue() {
      return this.value.getCurrentValue();
   }

   @Override
   public void setValue(String value) {
      this.value.setCurrentValue(value);
   }

   public void append(char codePoint) {
      if (this.getValue().length() >= this.maxLength) {
         return;
      }
      this.setValue(this.getValue() + codePoint);
   }

   public void backspace() {
      String current = this.getValue();
      if (!current.isEmpty()) {
         this.setValue(current.substring(0, current.length() - 1));
      }
   }
}
