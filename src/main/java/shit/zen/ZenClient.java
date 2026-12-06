package shit.zen;

import shit.zen.modules.ModuleManager;

/**
 * Facade used by the ported master UI code. Real state lives in {@link ZenFeiyu};
 * this keeps the original call sites ({@code ZenClient.getInstance()...}) intact.
 */
public class ZenClient {
   public static String configDir = System.getProperty("user.home") + java.io.File.separator + ".zen";
   private static final ZenClient INSTANCE = new ZenClient();
   private static final ConfigFacade CONFIG = new ConfigFacade();

   public static ZenClient getInstance() {
      return INSTANCE;
   }

   public static boolean isReady() {
      return ZenFeiyu.getInstance() != null;
   }

   public ModuleManager getModuleManager() {
      return ZenFeiyu.getInstance().getModuleManager();
   }

   public ConfigFacade getConfigManager() {
      return CONFIG;
   }

   public static class ConfigFacade {
      public void saveAll() {
         try {
            if (ZenFeiyu.getInstance() != null && ZenFeiyu.getInstance().getFileManager() != null) {
               ZenFeiyu.getInstance().getFileManager().save();
            }
         } catch (Throwable ignored) {
            // The clean test instance has no client folder yet; never crash the GUI for it.
         }
      }
   }
}
