package shit.zen.render;

import shit.zen.utils.renderer.Fonts;
import shit.zen.utils.renderer.text.CustomTextRenderer;
import java.util.HashMap;
import java.util.Map;

/**
 * Master ZenFeiyu font presets backed by 1.21.11 atlas fonts. Each requested
 * size gets its own atlas so glyphs are rasterised at their final pixel size
 * instead of being scaled from a shared 32px atlas (which looked blurry).
 */
public final class FontPresets {
   private static final Map<String, FontRenderer> CACHE = new HashMap<>();

   private FontPresets() {
   }

   public static CustomTextRenderer rendererFor(String key) {
      return switch (key) {
         case "pingfang" -> Fonts.harmony;
         case "product_sans_regular" -> Fonts.productSans;
         case "asta" -> Fonts.poppinsBold;
         case "poppins_regular" -> Fonts.poppins;
         case "poppins_medium" -> Fonts.poppinsMedium;
         case "poppins_bold" -> Fonts.poppinsBold;
         case "zenicon" -> Fonts.zenIcon;
         case "museo" -> Fonts.zenUiExtraBold;
         case "material" -> Fonts.material;
         case "axiforma_bold" -> Fonts.zenUiBold;
         case "axiforma_extrabold" -> Fonts.zenUiExtraBold;
         default -> Fonts.zenUi;
      };
   }

   public static float baseSizeFor(String key) {
      return "material".equals(key) ? 24.0F : 32.0F;
   }

   private static FontRenderer sized(String key, float size) {
      String cacheKey = key + '@' + size;
      return CACHE.computeIfAbsent(cacheKey, k -> {
         int px = Math.max(6, Math.round(size));
         CustomTextRenderer renderer;
         switch (key) {
            case "pingfang" -> renderer = Fonts.sized("pingfang_sc_regular", px, 0, 0xFFFF, px <= 14 ? 2048 : 4096, 2);
            case "asta" -> renderer = Fonts.sized("AstaSans-Medium", px, 0, 255, 2048, 2);
            case "museo" -> renderer = Fonts.sized("MuseoSansCyrl-900", px, 0, 255, 1024, 2);
            case "material" -> renderer = Fonts.sized("MaterialIcons-Regular", px, 0xE000, 0xEFFF, 2048, 2);
            case "zenicon" -> renderer = Fonts.sized("zenicon-Regular", px, 0xE000, 0xEFFF, 1024, 2);
            case "product_sans_regular" -> renderer = Fonts.sized("product_sans_regular", px, 0, 255, 1024, 2);
            case "poppins_regular" -> renderer = Fonts.sized("Poppins-Regular", px, 0, 255, 1024, 2);
            case "poppins_medium" -> renderer = Fonts.sized("Poppins-Medium", px, 0, 255, 1024, 2);
            case "poppins_bold" -> renderer = Fonts.sized("Poppins-Bold", px, 0, 255, 1024, 2);
            case "axiforma_bold" -> renderer = Fonts.sized("axiforma_bold", px, 0, 255, 1024, 2);
            case "axiforma_extrabold" -> renderer = Fonts.sized("axiforma_extrabold", px, 0, 255, 1024, 2);
            default -> renderer = Fonts.sized("axiforma_regular", px, 0, 255, 1024, 2);
         }
         return new FontRenderer(key, size, renderer, px);
      });
   }

   public static FontRenderer pingfang(float size) {
      return sized("pingfang", size);
   }

   public static FontRenderer productSans(float size) {
      return sized("product_sans_regular", size);
   }

   public static FontRenderer astaSans(float size) {
      return sized("asta", size);
   }

   public static FontRenderer poppinsRegular(float size) {
      return sized("poppins_regular", size);
   }

   public static FontRenderer poppinsMedium(float size) {
      return sized("poppins_medium", size);
   }

   public static FontRenderer poppinsBold(float size) {
      return sized("poppins_bold", size);
   }

   public static FontRenderer zenIcon(float size) {
      return sized("zenicon", size);
   }

   public static FontRenderer museoSans(float size) {
      return sized("museo", size);
   }

   public static FontRenderer materialIcons(float size) {
      return sized("material", size);
   }

   public static FontRenderer axiformaBold(float size) {
      return sized("axiforma_bold", size);
   }

   public static FontRenderer axiformaRegular(float size) {
      return sized("axiforma_regular", size);
   }

   public static FontRenderer axiformaExtraBold(float size) {
      return sized("axiforma_extrabold", size);
   }
}
