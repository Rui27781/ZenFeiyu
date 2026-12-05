package shit.zen.modules.impl.render;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Matrix4f;

public final class Render3DUtils {
   private static GpuBufferSlice levelProjection;
   private static ProjectionType levelProjectionType = ProjectionType.PERSPECTIVE;

   private Render3DUtils() {
   }

   private static Minecraft mc() {
      return Minecraft.getInstance();
   }

   public static void register() {
      NeoForge.EVENT_BUS.register(new LevelProjectionListener());
   }

   public static MultiBufferSource.BufferSource bufferSource() {
      return mc().renderBuffers().bufferSource();
   }

   public static void filledBox(PoseStack stack, AABB box, float red, float green, float blue, float alpha) {
      MultiBufferSource.BufferSource source = mc().renderBuffers().bufferSource();
      VertexConsumer consumer = source.getBuffer(EspRenderTypes.filledBox());
      withLevelProjection(() -> {
         ShapeRenderer.renderShape(
            stack, consumer, net.minecraft.world.phys.shapes.Shapes.create(box), 0.0, 0.0, 0.0,
            ((int) (alpha * 255.0F) << 24) | ((int) (red * 255.0F) << 16) | ((int) (green * 255.0F) << 8) | (int) (blue * 255.0F),
            alpha
         );
         source.endLastBatch();
      });
   }

   public static void outlinedBox(PoseStack stack, AABB box, float red, float green, float blue, float alpha) {
      MultiBufferSource.BufferSource source = mc().renderBuffers().bufferSource();
      VertexConsumer consumer = source.getBuffer(EspRenderTypes.outlinedBox());
      withLevelProjection(() -> {
         lineBox(stack.last(), consumer, box, red, green, blue, alpha);
         source.endLastBatch();
      });
   }

   private static void lineBox(PoseStack.Pose pose, VertexConsumer consumer, AABB box,
                               float red, float green, float blue, float alpha) {
      float x1 = (float) box.minX;
      float y1 = (float) box.minY;
      float z1 = (float) box.minZ;
      float x2 = (float) box.maxX;
      float y2 = (float) box.maxY;
      float z2 = (float) box.maxZ;
      edge(pose, consumer, x1, y1, z1, x2, y1, z1, red, green, blue, alpha);
      edge(pose, consumer, x1, y1, z1, x1, y2, z1, red, green, blue, alpha);
      edge(pose, consumer, x1, y1, z1, x1, y1, z2, red, green, blue, alpha);
      edge(pose, consumer, x2, y2, z2, x1, y2, z2, red, green, blue, alpha);
      edge(pose, consumer, x2, y2, z2, x2, y1, z2, red, green, blue, alpha);
      edge(pose, consumer, x2, y2, z2, x2, y2, z1, red, green, blue, alpha);
      edge(pose, consumer, x1, y2, z2, x1, y2, z1, red, green, blue, alpha);
      edge(pose, consumer, x1, y2, z1, x2, y2, z1, red, green, blue, alpha);
      edge(pose, consumer, x2, y1, z1, x2, y2, z1, red, green, blue, alpha);
      edge(pose, consumer, x1, y1, z2, x2, y1, z2, red, green, blue, alpha);
      edge(pose, consumer, x2, y1, z2, x2, y2, z2, red, green, blue, alpha);
      edge(pose, consumer, x1, y1, z2, x1, y2, z2, red, green, blue, alpha);
   }

   private static void edge(PoseStack.Pose pose, VertexConsumer consumer, float x1, float y1, float z1,
                            float x2, float y2, float z2, float red, float green, float blue, float alpha) {
      // The LINES pipeline's vertex format is POSITION_COLOR_NORMAL_LINE_WIDTH in 1.21.11;
      // omitting normal/line width makes BufferBuilder.build() throw.
      consumer.addVertex(pose, x1, y1, z1).setColor(red, green, blue, alpha)
              .setNormal(0.0F, 1.0F, 0.0F).setLineWidth(2.0F);
      consumer.addVertex(pose, x2, y2, z2).setColor(red, green, blue, alpha)
              .setNormal(0.0F, 1.0F, 0.0F).setLineWidth(2.0F);
   }

   public static void lineStrip(PoseStack stack, List<Vec3> points, Vec3 camera, float red, float green, float blue, float alpha, double width) {
      if (points.size() < 2) {
         return;
      }

      MultiBufferSource.BufferSource source = mc().renderBuffers().bufferSource();
      VertexConsumer consumer = source.getBuffer(EspRenderTypes.lineStrip(width));
      Matrix4f matrix = stack.last().pose();
      withLevelProjection(() -> {
         for (Vec3 point : points) {
            consumer.addVertex(matrix, (float)(point.x - camera.x), (float)(point.y - camera.y), (float)(point.z - camera.z))
               .setColor(red, green, blue, alpha);
         }

         source.endLastBatch();
      });
   }

   private static void withLevelProjection(Runnable draw) {
      GpuBufferSlice saved = RenderSystem.getProjectionMatrixBuffer();
      ProjectionType savedType = RenderSystem.getProjectionType();
      GpuBufferSlice level = levelProjection;
      boolean override = level != null && level != saved;

      if (override) {
         RenderSystem.setProjectionMatrix(level, levelProjectionType);
      }

      try {
         draw.run();
      } finally {
         if (override) {
            RenderSystem.setProjectionMatrix(saved, savedType);
         }
      }
   }

   private static void captureLevelProjection() {
      GpuBufferSlice slice = RenderSystem.getProjectionMatrixBuffer();
      if (slice != null) {
         levelProjection = slice;
         levelProjectionType = RenderSystem.getProjectionType();
      }
   }

   public static final class LevelProjectionListener {
      @SubscribeEvent
      public void onLevelStage(RenderLevelStageEvent.AfterLevel event) {
         captureLevelProjection();
      }
   }
}
