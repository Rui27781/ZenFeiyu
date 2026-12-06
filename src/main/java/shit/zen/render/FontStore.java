package shit.zen.render;

import shit.zen.utils.renderer.Fonts;

/**
 * Font registry exposed under the names the master ZenFeiyu ClickGui uses.
 * The actual TTF loading lives in {@link Fonts}.
 */
public final class FontStore {
   public static ZenFont AXIFORMA_REGULAR_14;
   public static ZenFont AXIFORMA_REGULAR_16;
   public static ZenFont AXIFORMA_BOLD_13;
   public static ZenFont AXIFORMA_BOLD_16;
   public static ZenFont AXIFORMA_EXTRABOLD_18;
   public static ZenFont AXIFORMA_BOLD_18;
   public static ZenFont PINGFANG_12;
   public static ZenFont PINGFANG_16;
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
      AXIFORMA_REGULAR_14 = new ZenFont(Fonts.zenUi, 14.0F);
      AXIFORMA_REGULAR_16 = new ZenFont(Fonts.zenUi, 16.0F);
      AXIFORMA_BOLD_13 = new ZenFont(Fonts.zenUiBold, 13.0F);
      AXIFORMA_BOLD_16 = new ZenFont(Fonts.zenUiBold, 16.0F);
      AXIFORMA_EXTRABOLD_18 = new ZenFont(Fonts.zenUiExtraBold, 18.0F);
      AXIFORMA_BOLD_18 = new ZenFont(Fonts.zenUiBold, 18.0F);
      PINGFANG_12 = new ZenFont(Fonts.harmony, 12.0F);
      PINGFANG_16 = new ZenFont(Fonts.harmony, 16.0F);
      MATERIAL_14 = new ZenFont(Fonts.material, 14.0F, 24.0F);
      MATERIAL_20 = new ZenFont(Fonts.material, 20.0F, 24.0F);
   }
}
