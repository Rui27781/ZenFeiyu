package shit.zen.modules;

import shit.zen.ZenFeiyu;
import shit.zen.modules.impl.render.ClickGUIModule;
import shit.zen.modules.impl.render.HUD;
import shit.zen.ui.notification.Notification;
import shit.zen.ui.notification.NotificationLevel;
import shit.zen.utils.SmoothAnimationTimer;
import shit.zen.values.HasValue;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvents;

public class Module extends HasValue {
   protected static final Minecraft mc = Minecraft.getInstance();
   public static boolean update = true;
   private final SmoothAnimationTimer animation = new SmoothAnimationTimer(100.0F);
   private String name;
   private String prettyName;
   private String description;
   private String suffix;
   private Category category;
   private boolean enabled;
   private int minPermission = 0;
   private int key;
   private final java.util.List<shit.zen.settings.Setting<?>> masterSettings = new java.util.ArrayList<>();

   public Module(String name, Category category) {
      this(name, "", category);
   }

   public Module(String name, String description, Category category) {
      this.name = name;
      this.description = description;
      this.category = category;
      super.setName(name);
      this.setPrettyName();
   }

   public void setSuffix(String suffix) {
      if (suffix == null) {
         this.suffix = null;
         update = true;
      } else if (!suffix.equals(this.suffix)) {
         this.suffix = suffix;
         update = true;
      }
   }

   private void setPrettyName() {
      StringBuilder builder = new StringBuilder();
      char[] chars = this.name.toCharArray();

      for (int i = 0; i < chars.length - 1; i++) {
         if (Character.isLowerCase(chars[i]) && Character.isUpperCase(chars[i + 1])) {
            builder.append(chars[i]).append(" ");
         } else {
            builder.append(chars[i]);
         }
      }

      builder.append(chars[chars.length - 1]);
      this.prettyName = builder.toString();
   }

   protected void initModule() {
      if (this.getClass().isAnnotationPresent(ModuleInfo.class)) {
         ModuleInfo moduleInfo = this.getClass().getAnnotation(ModuleInfo.class);
         this.name = moduleInfo.name();
         this.description = moduleInfo.description();
         this.category = moduleInfo.category();
         super.setName(this.name);
         this.setPrettyName();
         ZenFeiyu.getInstance().getHasValueManager().registerHasValue(this);
      }
   }

   public void onEnable() {
   }

   public void onDisable() {
   }

   public void setEnabled(boolean enabled) {
      try {
         ZenFeiyu naven = ZenFeiyu.getInstance();
         if (enabled) {
            this.enabled = true;
            naven.getEventManager().register(this);
            if (naven.getMasterEventBus() != null) { naven.getMasterEventBus().register(this); }
            this.onEnable();
            if (!(this instanceof ClickGUIModule) && naven.getModuleManager() != null) {
               HUD module = (HUD)naven.getModuleManager().getModule(HUD.class);
               if (module.moduleToggleSound.getCurrentValue()) {
                  mc.player.playSound(SoundEvents.WOODEN_BUTTON_CLICK_ON, 0.5F, 1.3F);
               }

               Notification notification = new Notification(NotificationLevel.SUCCESS, this.name + " Enabled!", 3000L);
               naven.getNotificationManager().addNotification(notification);
            }
         } else {
            this.enabled = false;
            naven.getEventManager().unregister(this);
            if (naven.getMasterEventBus() != null) { naven.getMasterEventBus().unregister(this); }
            this.onDisable();
            if (!(this instanceof ClickGUIModule) && naven.getModuleManager() != null) {
               HUD module = (HUD)naven.getModuleManager().getModule(HUD.class);
               if (module.moduleToggleSound.getCurrentValue()) {
                  mc.player.playSound(SoundEvents.WOODEN_BUTTON_CLICK_OFF, 0.5F, 0.8F);
               }

               Notification notification = new Notification(NotificationLevel.ERROR, this.name + " Disabled!", 3000L);
               naven.getNotificationManager().addNotification(notification);
            }
         }
      } catch (Exception var5) {
         var5.printStackTrace();
      }
   }

   public void toggle() {
      this.setEnabled(!this.enabled);
   }

   public SmoothAnimationTimer getAnimation() {
      return this.animation;
   }

   @Override
   public String getName() {
      return this.name;
   }

   public String getPrettyName() {
      return this.prettyName;
   }

   public String getDescription() {
      return this.description;
   }

   public String getSuffix() {
      return this.suffix;
   }

   public Category getCategory() {
      return this.category;
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public int getMinPermission() {
      return this.minPermission;
   }

   public int getKey() {
      return this.key;
   }

   /**
    * Adapts this module's Naven values to the master (1.20.1) {@code Setting}
    * contract used by the ported ZenFeiyu ClickGui.
    */
   public void addSetting(shit.zen.settings.Setting<?> setting) {
      this.masterSettings.add(setting);
   }

   public java.util.List<shit.zen.settings.Setting<?>> getSettings() {
      java.util.List<shit.zen.settings.Setting<?>> settings = new java.util.ArrayList<>();
      if (!this.masterSettings.isEmpty()) {
         settings.addAll(this.masterSettings);
         return settings;
      }
      for (shit.zen.values.Value value : ZenFeiyu.getInstance().getValueManager().getValuesByHasValue(this)) {
         switch (value.getValueType()) {
            case BOOLEAN:
               settings.add(new shit.zen.settings.impl.BooleanSetting(value.getBooleanValue()));
               break;
            case FLOAT:
               settings.add(new shit.zen.settings.impl.NumberSetting(value.getFloatValue()));
               break;
            case MODE:
               settings.add(new shit.zen.settings.impl.ModeSetting(value.getModeValue()));
               break;
            case STRING:
               settings.add(new shit.zen.settings.impl.StringSetting(value.getStringValue()));
               break;
            default:
               break;
         }
      }
      return settings;
   }

   public Module() {
   }

   public void setMinPermission(int minPermission) {
      this.minPermission = minPermission;
   }

   public void setKey(int key) {
      this.key = key;
   }
}
