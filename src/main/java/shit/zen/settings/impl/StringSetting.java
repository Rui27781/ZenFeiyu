package shit.zen.settings.impl;

import shit.zen.settings.Setting;
import shit.zen.values.impl.StringValue;

public class StringSetting extends Setting<String> {
   private final StringValue value;
   private String internal;
   private int maxLength = 64;

   public StringSetting(StringValue value) {
      super(value.getName());
      this.value = value;
      this.internal = value.getCurrentValue();
      this.setVisibility(value::isVisible);
   }

   public StringSetting(String name, String value) {
      super(name);
      this.value = null;
      this.internal = value;
   }

   public StringSetting(String name, String value, int maxLength) {
      this(name, value);
      this.maxLength = maxLength;
   }

   public StringSetting withDefault(String value) {
      this.setValue(value);
      return this;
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
      return this.value != null ? this.value.getCurrentValue() : this.internal;
   }

   @Override
   public void setValue(String value) {
      this.internal = value;
      if (this.value != null) {
         this.value.setCurrentValue(value);
      }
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
