package shit.zen.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Drawing context used by the ported master (ZenFeiyu) HUD and GUI code.
 *
 * <p>1.21.11 routes GUI drawing through {@link GuiGraphics}; this context keeps the
 * master API shape and will grow the draw primitives as the HUD elements are ported.
 * Right now it only carries the frame state so event records can hold it.</p>
 */
public class DrawContext {
   private final GuiGraphics guiGraphics;
   private final PoseStack poseStack;

   public DrawContext(GuiGraphics guiGraphics) {
      this(guiGraphics, new PoseStack());
   }

   public DrawContext(GuiGraphics guiGraphics, PoseStack poseStack) {
      this.guiGraphics = guiGraphics;
      this.poseStack = poseStack == null ? new PoseStack() : poseStack;
   }

   public GuiGraphics getGuiGraphics() {
      return this.guiGraphics;
   }

   public PoseStack getPoseStack() {
      return this.poseStack;
   }

   public void save() {
   }

   public void restore() {
   }

   public void translate(float x, float y) {
   }

   public void scale(float scaleX, float scaleY) {
   }

   public void rotate(float degrees) {
   }

   public void flush() {
   }
}
