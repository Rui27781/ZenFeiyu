package shit.zen.modules.impl.render;

import shit.zen.ZenFeiyu;
import shit.zen.modules.Category;
import shit.zen.modules.Module;
import shit.zen.modules.ModuleInfo;
import shit.zen.modules.ModuleManager;
import shit.zen.modules.impl.combat.Aura;
import shit.zen.utils.renderer.BlurUtils;
import shit.zen.utils.renderer.ShadowUtils;
import shit.zen.values.ValueBuilder;
import shit.zen.values.impl.BooleanValue;
import shit.zen.values.impl.FloatValue;
import com.mojang.blaze3d.vertex.PoseStack;

@ModuleInfo(
   name = "PostProcess",
   description = "Post process effects",
   category = Category.RENDER
)
public class PostProcess extends Module {
   private final BooleanValue blur = ValueBuilder.create(this, "Blur").setDefaultBooleanValue(true).build().getBooleanValue();
   private final FloatValue blurFPS = ValueBuilder.create(this, "Blur FPS")
      .setVisibility(this.blur::getCurrentValue)
      .setFloatStep(1.0F)
      .setDefaultFloatValue(90.0F)
      .setMinFloatValue(15.0F)
      .setMaxFloatValue(120.0F)
      .build()
      .getFloatValue();
   private final FloatValue strength = ValueBuilder.create(this, "Blur Strength")
      .setVisibility(this.blur::getCurrentValue)
      .setDefaultFloatValue(2.0F)
      .setMinFloatValue(0.0F)
      .setMaxFloatValue(19.0F)
      .setFloatStep(1.0F)
      .build()
      .getFloatValue();
   private final BooleanValue bloom = ValueBuilder.create(this, "Bloom").setDefaultBooleanValue(true).build().getBooleanValue();
   private final FloatValue bloomFPS = ValueBuilder.create(this, "Bloom FPS")
      .setVisibility(this.bloom::getCurrentValue)
      .setFloatStep(1.0F)
      .setDefaultFloatValue(90.0F)
      .setMinFloatValue(15.0F)
      .setMaxFloatValue(120.0F)
      .build()
      .getFloatValue();

   public void applyHudPostProcess(PoseStack stack) {

      if (!hasMaskConsumers()) {
         return;
      }

      if (this.blur.getCurrentValue()) {
         BlurUtils.onRenderAfterWorld(stack, this.blurFPS.getCurrentValue(), (int)this.strength.getCurrentValue());
      }

      if (this.bloom.getCurrentValue()) {
         ShadowUtils.onRenderAfterWorld(stack, this.bloomFPS.getCurrentValue());
      }
   }

   private static boolean hasMaskConsumers() {
      ModuleManager modules = ZenFeiyu.getInstance().getModuleManager();
      return isEnabled(modules, HUD.class)
         || isEnabled(modules, ItemTags.class)
         || isEnabled(modules, NameTags.class)
         || isEnabled(modules, EffectDisplay.class)
         || isEnabled(modules, Aura.class);
   }

   private static boolean isEnabled(ModuleManager modules, Class<? extends Module> type) {
      Module module = modules.getModule(type);
      return module != null && module.isEnabled();
   }
}
