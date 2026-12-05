package shit.zen.settings.impl;

import shit.zen.settings.Setting;
import java.util.ArrayList;
import java.util.List;

/** Placeholder for modules that expose a multi-choice value; unused values stay empty. */
public class MultiSelectSetting extends Setting<List<String>> {
   private final List<String> options;
   private final List<String> selected = new ArrayList<>();

   public MultiSelectSetting(String name, List<String> options) {
      super(name);
      this.options = options;
   }

   public List<String> getOptions() {
      return this.options;
   }

   @Override
   public List<String> getValue() {
      return this.selected;
   }

   @Override
   public void setValue(List<String> value) {
      this.selected.clear();
      if (value != null) {
         this.selected.addAll(value);
      }
   }

   public void toggle(String option) {
      if (!this.selected.remove(option)) {
         this.selected.add(option);
      }
   }
}
