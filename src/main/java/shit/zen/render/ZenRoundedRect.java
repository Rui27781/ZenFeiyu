package shit.zen.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.OptionalInt;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3x2f;
import shit.zen.render.GuiContext;

/**
 * 1.21.11 port of the master {@code RoundedRectShader}.
 *
 * <p>Master drew immediately with a GLSL SDF program and per-draw uniforms. On
 * 1.21.11 GUI drawing is deferred, so the same SDF shader is submitted as a
 * custom {@link RenderPipeline} after {@code GuiRenderer} has flushed. Uniforms
 * keep the master layout (HalfSize / Radii / Color1 / Color2 / Params) and the
 * fragment math is copied verbatim from master.</p>
 */
public final class ZenRoundedRect {
   private static final int VERTEX_STRIDE = 5 * Float.BYTES;
   private static final int UNIFORM_STRIDE = 5 * 4 * Float.BYTES;
   private static final int MAX_QUADS = 8192;

   private static final float[] VERTICES = new float[MAX_QUADS * 4 * 5];
   private static final float[] UNIFORMS = new float[MAX_QUADS * 20];
   private static int quads;

   private static RenderPipeline pipeline;

   private ZenRoundedRect() {
   }

   public static RenderPipeline pipeline() {
      if (pipeline == null) {
         VertexFormat format = VertexFormat.builder()
                 .add("Position", VertexFormatElement.POSITION)
                 .add("UV0", VertexFormatElement.UV0)
                 .build();
         pipeline = RenderPipeline.builder()
                 .withLocation(Identifier.fromNamespaceAndPath("heipixel", "pipeline/zen_rrect"))
                 .withVertexShader(Identifier.fromNamespaceAndPath("heipixel", "core/zen_rrect"))
                 .withFragmentShader(Identifier.fromNamespaceAndPath("heipixel", "core/zen_rrect"))
                 .withVertexFormat(format, VertexFormat.Mode.QUADS)
                 .withUniform("ZenRect", UniformType.UNIFORM_BUFFER)
                 .withBlend(BlendFunction.TRANSLUCENT)
                 .withCull(false)
                 .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                 .withDepthWrite(false)
                 .build();
      }
      return pipeline;
   }

   public static boolean submit(float x, float y, float width, float height,
                                float topLeft, float topRight, float bottomRight, float bottomLeft,
                                int color1, int color2, boolean gradient, float strokeWidth) {
      if (quads >= MAX_QUADS || width <= 0.0F || height <= 0.0F) {
         return false;
      }
      Matrix3x2f pose = currentPose();
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft == null || minecraft.getWindow() == null) {
         return false;
      }
      float screenWidth = minecraft.getWindow().getGuiScaledWidth();
      float screenHeight = minecraft.getWindow().getGuiScaledHeight();
      if (screenWidth <= 0.0F || screenHeight <= 0.0F) {
         return false;
      }

      float x2 = x + width;
      float y2 = y + height;
      float centerX = (x + x2) * 0.5F;
      float centerY = (y + y2) * 0.5F;
      float halfW = width * 0.5F;
      float halfH = height * 0.5F;
      float maxRadius = Math.min(halfW, halfH);

      float[] radii = {
              clampRadius(topLeft, maxRadius), clampRadius(topRight, maxRadius),
              clampRadius(bottomRight, maxRadius), clampRadius(bottomLeft, maxRadius)
      };

      int base = quads * 20;
      UNIFORMS[base] = halfW;
      UNIFORMS[base + 1] = halfH;
      UNIFORMS[base + 2] = 0.0F;
      UNIFORMS[base + 3] = 0.0F;
      UNIFORMS[base + 4] = radii[0];
      UNIFORMS[base + 5] = radii[1];
      UNIFORMS[base + 6] = radii[2];
      UNIFORMS[base + 7] = radii[3];
      writeColor(UNIFORMS, base + 8, color1);
      writeColor(UNIFORMS, base + 12, color2);
      UNIFORMS[base + 16] = strokeWidth;
      UNIFORMS[base + 17] = gradient ? 1.0F : 0.0F;
      UNIFORMS[base + 18] = 0.0F;
      UNIFORMS[base + 19] = 0.0F;

      float expand = 1.0F;
      float[] offsets = {-halfW - expand, -halfH - expand, halfW + expand, -halfH - expand,
              halfW + expand, halfH + expand, -halfW - expand, halfH + expand};
      float[] uvs = {0.0F, 0.0F, 1.0F, 0.0F, 1.0F, 1.0F, 0.0F, 1.0F};
      int vertexBase = quads * 20;
      for (int i = 0; i < 4; i++) {
         float localX = offsets[i * 2];
         float localY = offsets[i * 2 + 1];
         float worldX = centerX + localX;
         float worldY = centerY + localY;
         float transformedX = pose.m00() * worldX + pose.m10() * worldY + pose.m20();
         float transformedY = pose.m01() * worldX + pose.m11() * worldY + pose.m21();
         VERTICES[vertexBase + i * 5] = transformedX / screenWidth * 2.0F - 1.0F;
         VERTICES[vertexBase + i * 5 + 1] = 1.0F - transformedY / screenHeight * 2.0F;
         VERTICES[vertexBase + i * 5 + 2] = 0.0F;
         VERTICES[vertexBase + i * 5 + 3] = uvs[i * 2];
         VERTICES[vertexBase + i * 5 + 4] = uvs[i * 2 + 1];
      }
      quads++;
      return true;
   }

   public static void flush() {
      if (quads == 0) {
         return;
      }
      int quadCount = quads;
      quads = 0;
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft == null || minecraft.getMainRenderTarget() == null) {
         return;
      }
      try {
         RenderPipeline renderPipeline = pipeline();
         int vertexBytes = quadCount * 4 * VERTEX_STRIDE;
         int uniformBytes = quadCount * UNIFORM_STRIDE;
         ByteBuffer vertexData = ByteBuffer.allocateDirect(vertexBytes).order(ByteOrder.nativeOrder());
         for (int i = 0; i < quadCount * 20; i++) {
            vertexData.putFloat(VERTICES[i]);
         }
         vertexData.flip();
         ByteBuffer uniformData = ByteBuffer.allocateDirect(uniformBytes).order(ByteOrder.nativeOrder());
         for (int i = 0; i < quadCount * 20; i++) {
            uniformData.putFloat(UNIFORMS[i]);
         }
         uniformData.flip();

         var device = RenderSystem.getDevice();
         CommandEncoder encoder = device.createCommandEncoder();
         GpuBuffer vertexBuffer = device.createBuffer(() -> "zen-rrect-vertices", GpuBuffer.USAGE_VERTEX, vertexBytes);
         GpuBuffer uniformBuffer = device.createBuffer(() -> "zen-rrect-uniforms", GpuBuffer.USAGE_UNIFORM, uniformBytes);
         encoder.writeToBuffer(new GpuBufferSlice(vertexBuffer, 0L, vertexBytes), vertexData);
         encoder.writeToBuffer(new GpuBufferSlice(uniformBuffer, 0L, uniformBytes), uniformData);
         try (RenderPass pass = encoder.createRenderPass(() -> "zen-rrect",
                 minecraft.getMainRenderTarget().getColorTextureView(), OptionalInt.empty())) {
            pass.setPipeline(renderPipeline);
            pass.setVertexBuffer(0, vertexBuffer);
            for (int i = 0; i < quadCount; i++) {
               pass.setUniform("ZenRect", new GpuBufferSlice(uniformBuffer, (long) i * UNIFORM_STRIDE, UNIFORM_STRIDE));
               pass.draw(i * 4, 4);
            }
         }
         vertexBuffer.close();
         uniformBuffer.close();
      } catch (Throwable throwable) {
         throwable.printStackTrace();
      }
   }

   private static Matrix3x2f currentPose() {
      var graphics = GuiContext.get();
      return graphics == null ? new Matrix3x2f() : graphics.pose();
   }

   private static float clampRadius(float radius, float maxRadius) {
      return Math.min(Math.max(radius, 0.0F), maxRadius);
   }

   private static void writeColor(float[] target, int offset, int argb) {
      target[offset] = ((argb >> 16) & 0xFF) / 255.0F;
      target[offset + 1] = ((argb >> 8) & 0xFF) / 255.0F;
      target[offset + 2] = (argb & 0xFF) / 255.0F;
      target[offset + 3] = ((argb >>> 24) & 0xFF) / 255.0F;
   }
}
