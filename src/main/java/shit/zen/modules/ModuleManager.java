package shit.zen.modules;

import shit.zen.ZenFeiyu;
import shit.zen.events.api.EventTarget;
import shit.zen.events.impl.EventKey;
import shit.zen.events.impl.EventMouseClick;
import shit.zen.exceptions.NoSuchModuleException;
import shit.zen.hud.AttackTargetHud;
import shit.zen.hud.KeyBindsHud;
import shit.zen.hud.ModuleListHud;
import shit.zen.hud.PotionEffectsHud;
import shit.zen.hud.TargetHud;
import shit.zen.modules.impl.client.FreeLook;
import shit.zen.modules.impl.client.MusicPlayer;
import shit.zen.modules.impl.combat.AimAssist;
import shit.zen.modules.impl.combat.AntiBots;
import shit.zen.modules.impl.combat.AttackCrystal;
import shit.zen.modules.impl.combat.Aura;
import shit.zen.modules.impl.combat.AutoThrow;
import shit.zen.modules.impl.combat.AutoClicker;
import shit.zen.modules.impl.combat.Criticals;
import shit.zen.modules.impl.combat.GhostHand;
import shit.zen.modules.impl.misc.MidPearl;
import shit.zen.modules.impl.combat.Velocity;
import shit.zen.modules.impl.misc.AntiFireball;
import shit.zen.modules.impl.misc.AutoTools;
import shit.zen.modules.impl.misc.ChestStealer;
import shit.zen.modules.impl.misc.ClientFriend;
import shit.zen.modules.impl.misc.Disabler;
import shit.zen.modules.impl.misc.FastPlace;
import shit.zen.modules.impl.misc.Helper;
import shit.zen.modules.impl.misc.InventoryCleaner;
import shit.zen.modules.impl.misc.ItemTracker;
import shit.zen.modules.impl.misc.KillSay;
import shit.zen.modules.impl.misc.PearlPrediction;
import shit.zen.modules.impl.misc.Spammer;
import shit.zen.modules.impl.misc.Teams;
import shit.zen.modules.impl.move.AutoMLG;
import shit.zen.modules.impl.move.Blink;
import shit.zen.modules.impl.move.FastWeb;
import shit.zen.modules.impl.move.LongJump;
import shit.zen.modules.impl.move.NoJumpDelay;
import shit.zen.modules.impl.move.NoSlow;
import shit.zen.modules.impl.move.SafeWalk;
import shit.zen.modules.impl.move.Scaffold;
import shit.zen.modules.impl.move.Sprint;
import shit.zen.modules.impl.move.Stuck;
import shit.zen.modules.impl.render.Animations;
import shit.zen.modules.impl.render.AntiBlindness;
import shit.zen.modules.impl.render.AntiNausea;
import shit.zen.modules.impl.render.ChestESP;
import shit.zen.modules.impl.render.AspectRatio;
import shit.zen.modules.impl.render.ClickGUIModule;
import shit.zen.modules.impl.render.Compass;
import shit.zen.modules.impl.render.EffectDisplay;
import shit.zen.modules.impl.render.FullBright;
import shit.zen.modules.impl.render.Glow;
import shit.zen.modules.impl.render.HUD;
import shit.zen.modules.impl.render.Interface;
import shit.zen.modules.impl.render.ItemTags;
import shit.zen.modules.impl.render.MotionBlur;
import shit.zen.modules.impl.render.NameProtect;
import shit.zen.modules.impl.render.NameTags;
import shit.zen.modules.impl.render.NoHurtCam;
import shit.zen.modules.impl.render.NoRender;
import shit.zen.modules.impl.render.PostProcess;
import shit.zen.modules.impl.render.Projectile;
import shit.zen.modules.impl.render.Scoreboard;
import shit.zen.modules.impl.render.ScoreboardSpoof;
import shit.zen.modules.impl.render.TimeChanger;
import shit.zen.modules.impl.render.ViewClip;
import shit.zen.modules.impl.render.Watermark;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ModuleManager {
   private static final Logger log = LogManager.getLogger(ModuleManager.class);
   private final List<Module> modules = new ArrayList<>();
   private final Map<Class<? extends Module>, Module> classMap = new HashMap<>();
   private final Map<String, Module> nameMap = new HashMap<>();

   public ModuleManager() {
      try {
         this.initModules();
         this.modules.sort((o1, o2) -> o1.getName().compareToIgnoreCase(o2.getName()));
      } catch (Exception var2) {
         log.error("Failed to initialize modules", var2);
         throw new RuntimeException(var2);
      }

      ZenFeiyu.getInstance().getEventManager().register(this);
   }

   private void initModules() {
      this.registerModule(
         new FreeLook(),
         new MusicPlayer(),
         new PotionEffectsHud(),
         new Watermark(),
         new Interface(),
         new ModuleListHud(),
         new TargetHud(),
         new AttackTargetHud(),
         new KeyBindsHud(),
         new Aura(),
         new Criticals(),
         new AutoThrow(),
         new MidPearl(),
         new Animations(),
         new PearlPrediction(),
         new GhostHand(),
         new HUD(),
         new Velocity(),
         new NameTags(),
         new ChestStealer(),
         new InventoryCleaner(),
         new Scaffold(),
         new AntiBots(),
         new Sprint(),
         new ChestESP(),
         new ClickGUIModule(),
         new Teams(),
         new Glow(),
         new ItemTracker(),
         new AutoMLG(),
         new ClientFriend(),
         new NoJumpDelay(),
         new FastPlace(),
         new AntiFireball(),
         new Stuck(),
         new ScoreboardSpoof(),
         new AutoTools(),
         new ViewClip(),
         new Disabler(),
         new Projectile(),
         new TimeChanger(),
         new FullBright(),
         new AspectRatio(),
         new NameProtect(),
         new NoHurtCam(),
         new AutoClicker(),
         new AntiBlindness(),
         new AntiNausea(),
         new Scoreboard(),
         new Compass(),
         new Spammer(),
         new KillSay(),
         new Blink(),
         new FastWeb(),
         new PostProcess(),
         new AttackCrystal(),
         new EffectDisplay(),
         new NoRender(),
         new ItemTags(),
         new SafeWalk(),
         new AimAssist(),
         new MotionBlur(),
         new Helper(),
         new NoSlow(),
         new LongJump()
      );
   }

   private void registerModule(Module... modules) {
      for (Module module : modules) {
         this.registerModule(module);
      }
   }

   private void registerModule(Module module) {
      module.initModule();
      this.modules.add(module);
      this.classMap.put((Class<? extends Module>)module.getClass(), module);
      this.nameMap.put(module.getName().toLowerCase(), module);
   }

   public List<Module> getModulesByCategory(Category category) {
      List<Module> modules = new ArrayList<>();

      for (Module module : this.modules) {
         if (module.getCategory() == category) {
            modules.add(module);
         }
      }

      return modules;
   }

   public Module getModule(Class<? extends Module> clazz) {
      Module module = this.classMap.get(clazz);
      if (module == null) {
         throw new NoSuchModuleException();
      } else {
         return module;
      }
   }

   public Module getModule(String name) {
      Module module = this.nameMap.get(name.toLowerCase());
      if (module == null) {
         throw new NoSuchModuleException();
      } else {
         return module;
      }
   }

   @EventTarget
   public void onKey(EventKey e) {
      if (e.isState() && Minecraft.getInstance().screen == null) {
         for (Module module : this.modules) {
            if (module.getKey() == e.getKey()) {
               module.toggle();
            }
         }
      }
   }

   @EventTarget
   public void onKey(EventMouseClick e) {
      if (!e.isState() && (e.getKey() == 3 || e.getKey() == 4)) {
         for (Module module : this.modules) {
            if (module.getKey() == -e.getKey()) {
               module.toggle();
            }
         }
      }
   }

   public List<Module> getModules() {
      return this.modules;
   }
}
