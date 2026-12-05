package shit.zen.modules.impl.render;

import shit.zen.modules.Category;
import shit.zen.modules.Module;
import shit.zen.modules.ModuleInfo;
import shit.zen.gui.NewClickGui;

@ModuleInfo(
   name = "ClickGUI",
   category = Category.RENDER,
   description = "The ClickGUI"
)
public class ClickGUIModule extends Module {
   NewClickGui clickGUI = null;

   @Override
   protected void initModule() {
      super.initModule();
      this.setKey(344);
   }

   @Override
   public void onEnable() {
      try {
         if (this.clickGUI == null) {
            this.clickGUI = new NewClickGui();
         }

         mc.setScreen(this.clickGUI);
      } catch (Throwable t) {
         t.printStackTrace();
      }
      this.toggle();
   }
}
