package shit.zen.settings;

/**
 * Mirrors the master (1.20.1) setting contract used by the ZenFeiyu ClickGui.
 *
 * <p>Values live in the Naven value system ({@code shit.zen.values}); these
 * wrappers only expose them through the API the ported GUI expects.</p>
 */
public abstract class Setting<T> {
   private final String name;
   private SettingVisibility visibility = () -> true;

   protected Setting(String name) {
      this.name = name;
   }

   public String getName() {
      return this.name;
   }

   public SettingVisibility getVisibility() {
      return this.visibility;
   }

   public void setVisibility(SettingVisibility visibility) {
      this.visibility = visibility == null ? () -> true : visibility;
   }

   public boolean isVisible() {
      return this.visibility.displayable();
   }

   public abstract T getValue();

   public abstract void setValue(T value);

   public void onChanged(T oldValue, T newValue) {
   }
}
