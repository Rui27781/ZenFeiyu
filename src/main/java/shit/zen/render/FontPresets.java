package shit.zen.render;

import shit.zen.utils.renderer.Fonts;
import shit.zen.utils.renderer.text.CustomTextRenderer;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/** Master ZenFeiyu font presets mapped onto the 1.21.11 atlas fonts. */
public final class FontPresets {
   private static final Map<String, FontRenderer> CACHE = new HashMap<>();

   private FontPresets() {
   }

   private static FontRenderer get(String key, float size, Supplier<CustomTextRenderer> supplier, float base) {
      String cacheKey = key + "@" + size;
      return CACHE.computeIfAbsent(cacheKey, k -> new FontRenderer(key, size, supplier.get(), base));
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

   public static FontRenderer pingfang(float size) {
      return get("pingfang", size, () -> Fonts.harmony, 32.0F);
   }

   public static FontRenderer productSans(float size) {
      return get("product_sans_regular", size, () -> Fonts.productSans, 32.0F);
   }

   public static FontRenderer astaSans(float size) {
      return get("asta", size, () -> Fonts.poppinsBold, 32.0F);
   }

   public static FontRenderer poppinsRegular(float size) {
      return get("poppins_regular", size, () -> Fonts.poppins, 32.0F);
   }

   public static FontRenderer poppinsMedium(float size) {
      return get("poppins_medium", size, () -> Fonts.poppinsMedium, 32.0F);
   }

   public static FontRenderer poppinsBold(float size) {
      return get("poppins_bold", size, () -> Fonts.poppinsBold, 32.0F);
   }

   public static FontRenderer zenIcon(float size) {
      return get("zenicon", size, () -> Fonts.zenIcon, 32.0F);
   }

   public static FontRenderer museoSans(float size) {
      return get("museo", size, () -> Fonts.zenUiExtraBold, 32.0F);
   }

   public static FontRenderer materialIcons(float size) {
      return get("material", size, () -> Fonts.material, 24.0F);
   }

   public static FontRenderer axiformaBold(float size) {
      return get("axiforma_bold", size, () -> Fonts.zenUiBold, 32.0F);
   }

   public static FontRenderer axiformaRegular(float size) {
      return get("axiforma_regular", size, () -> Fonts.zenUi, 32.0F);
   }

   public static FontRenderer axiformaExtraBold(float size) {
      return get("axiforma_extrabold", size, () -> Fonts.zenUiExtraBold, 32.0F);
   }
}
