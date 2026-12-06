package shit.zen.render;

import shit.zen.utils.renderer.Fonts;

/**
 * Font registry exposed under the names the master ZenFeiyu ClickGui uses.
 * Every entry bakes its atlas at the exact pixel size it is drawn at, so glyphs
 * stay sharp instead of being scaled down from a shared 32px atlas.
 */
public final class FontStore {
   public static ZenFont AXIFORMA_REGULAR_14;
   public static ZenFont AXIFORMA_REGULAR_16;
   public static ZenFont AXIFORMA_REGULAR_18;
   public static ZenFont AXIFORMA_BOLD_13;
   public static ZenFont AXIFORMA_BOLD_16;
   public static ZenFont AXIFORMA_BOLD_18;
   public static ZenFont AXIFORMA_EXTRABOLD_16;
   public static ZenFont AXIFORMA_EXTRABOLD_18;
   public static ZenFont PINGFANG_12;
   public static ZenFont PINGFANG_16;
   public static ZenFont PINGFANG_18;
   public static ZenFont ICON_18;
   public static ZenFont ICON_30;
   public static ZenFont ZENICON_28;
   public static ZenFont MATERIAL_14;
   public static ZenFont MATERIAL_20;

   private static boolean initialized;

   private FontStore() {
   }

   public static void ensureInitialized() {
      if (initialized) {
         return;
      }
      initialized = true;

      AXIFORMA_REGULAR_14 = text("axiforma_regular", 14);
      AXIFORMA_REGULAR_16 = text("axiforma_regular", 16);
      AXIFORMA_REGULAR_18 = text("axiforma_regular", 18);
      AXIFORMA_BOLD_13 = text("axiforma_bold", 13);
      AXIFORMA_BOLD_16 = text("axiforma_bold", 16);
      AXIFORMA_BOLD_18 = text("axiforma_bold", 18);
      AXIFORMA_EXTRABOLD_16 = text("axiforma_extrabold", 16);
      AXIFORMA_EXTRABOLD_18 = text("axiforma_extrabold", 18);

      PINGFANG_12 = text("pingfang_sc_regular", 12);
      PINGFANG_16 = text("pingfang_sc_regular", 16);
      PINGFANG_18 = text("pingfang_sc_regular", 18);

      ICON_18 = icons("icon", 18);
      ICON_30 = icons("icon", 30);
      ZENICON_28 = icons("zenicon-Regular", 28);

      MATERIAL_14 = material(14);
      MATERIAL_20 = material(20);
   }

   private static ZenFont text(String name, int px) {
      int texture = px <= 16 ? 1024 : 2048;
      return new ZenFont(Fonts.sized(name, px, 0, 255, texture, 2), px, px);
   }

   private static ZenFont icons(String name, int px) {
      int texture = px <= 18 ? 1024 : 2048;
      return new ZenFont(Fonts.sized(name, px, 0xE000, 0xEFFF, texture, 2), px, px);
   }

   private static ZenFont material(int px) {
      return new ZenFont(Fonts.sized("MaterialIcons-Regular", px, 0xE000, 0xEFFF, 2048, 2), px, px);
   }
}
