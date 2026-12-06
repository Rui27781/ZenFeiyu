package shit.zen;

import shit.zen.bridge.MasterEventBridge;
import shit.zen.commands.CommandManager;
import shit.zen.event.EventBus;
import shit.zen.events.api.EventManager;
import shit.zen.events.api.EventTarget;
import shit.zen.events.api.types.EventType;
import shit.zen.events.impl.EventRunTicks;
import shit.zen.events.impl.EventShutdown;
import shit.zen.files.FileManager;
import shit.zen.modules.ModuleManager;
import shit.zen.modules.impl.render.ClickGUIModule;
import shit.zen.ui.notification.NotificationManager;
import shit.zen.utils.EntityWatcher;
import shit.zen.utils.EventWrapper;
import shit.zen.utils.LogUtils;
import shit.zen.utils.NetworkUtils;
import shit.zen.utils.ServerUtils;
import shit.zen.utils.TickTimeHelper;
import shit.zen.utils.renderer.Fonts;
import shit.zen.utils.rotation.RotationManager;
import shit.zen.values.HasValueManager;
import shit.zen.values.ValueManager;
import java.awt.FontFormatException;
import java.io.IOException;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.neoforged.neoforge.common.NeoForge;

public class ZenFeiyu {
   public static final String CLIENT_NAME = "ZenFeiyu-Modern";
   public static final String CLIENT_DISPLAY_NAME = "ZenFeiyu";
   private static ZenFeiyu instance;
   private final EventManager eventManager;
   private final EventWrapper eventWrapper;
   private final ValueManager valueManager;
   private final HasValueManager hasValueManager;
   private final RotationManager rotationManager;
   public final ModuleManager moduleManager;
   private final CommandManager commandManager;
   private final FileManager fileManager;
   private final NotificationManager notificationManager;
   private final EventBus masterEventBus;
   public static float TICK_TIMER = 1.0F;
   public static int skipTicks = 0;
   public static Queue<Runnable> skipTasks = new ConcurrentLinkedQueue<>();

   private ZenFeiyu() {
      System.out.println("ZenFeiyu Init");
      instance = this;
      this.eventManager = new EventManager();
      this.masterEventBus = new EventBus();
      try {
         Fonts.loadFonts();
      } catch (IOException var2) {
         throw new RuntimeException(var2);
      } catch (FontFormatException var3) {
         throw new RuntimeException(var3);
      }

      this.eventWrapper = new EventWrapper();
      this.valueManager = new ValueManager();
      this.hasValueManager = new HasValueManager();
      this.moduleManager = new ModuleManager();
      this.rotationManager = new RotationManager();
      this.commandManager = new CommandManager();
      this.fileManager = new FileManager();
      this.notificationManager = new NotificationManager();
      this.fileManager.load();
      this.moduleManager.getModule(ClickGUIModule.class).setEnabled(false);
      this.eventManager.register(new MasterEventBridge(this.masterEventBus));
      this.eventManager.register(new shit.zen.hud.HudRenderer());
      net.neoforged.neoforge.common.NeoForge.EVENT_BUS.register(new shit.zen.bridge.ZenUiHook());
      if (Boolean.getBoolean("zen.debug.openGui")) {
         Thread debugThread = new Thread(() -> {
            try { Thread.sleep(22000L); } catch (InterruptedException ignored) { return; }
            net.minecraft.client.Minecraft minecraft = net.minecraft.client.Minecraft.getInstance();
            if (minecraft != null) {
               minecraft.execute(() -> minecraft.setScreen(new shit.zen.gui.NewClickGui()));
            }
         }, "zen-debug-gui");
         debugThread.setDaemon(true);
         debugThread.start();
      }
      this.eventManager.register(getInstance());
      this.eventManager.register(this.eventWrapper);
      this.eventManager.register(new RotationManager());
      this.eventManager.register(new NetworkUtils());
      this.eventManager.register(new ServerUtils());
      this.eventManager.register(new EntityWatcher());
      NeoForge.EVENT_BUS.register(this.eventWrapper);
   }

   public static void modRegister() {
      try {
         new ZenFeiyu();
      } catch (Exception var1) {
         System.err.println("Failed to load client");
         var1.printStackTrace(System.err);
      }
   }

   @EventTarget
   public void onShutdown(EventShutdown e) {
      this.fileManager.save();
      LogUtils.close();
   }

   @EventTarget(0)
   public void onEarlyTick(EventRunTicks e) {
      if (e.getType() == EventType.PRE) {
         TickTimeHelper.update();
      }
   }

   public static ZenFeiyu getInstance() {
      return instance;
   }

   public EventManager getEventManager() {
      return this.eventManager;
   }

   public EventWrapper getEventWrapper() {
      return this.eventWrapper;
   }

   public ValueManager getValueManager() {
      return this.valueManager;
   }

   public HasValueManager getHasValueManager() {
      return this.hasValueManager;
   }

   public RotationManager getRotationManager() {
      return this.rotationManager;
   }

   public EventBus getMasterEventBus() {
      return this.masterEventBus;
   }

   public ModuleManager getModuleManager() {
      return this.moduleManager;
   }

   public CommandManager getCommandManager() {
      return this.commandManager;
   }

   public FileManager getFileManager() {
      return this.fileManager;
   }

   public NotificationManager getNotificationManager() {
      return this.notificationManager;
   }
}
