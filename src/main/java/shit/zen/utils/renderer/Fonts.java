package shit.zen.utils.renderer;

import shit.zen.utils.renderer.text.CustomTextRenderer;
import java.awt.FontFormatException;
import java.io.IOException;

public class Fonts {
   public static CustomTextRenderer opensans;
   public static CustomTextRenderer harmony;
   public static CustomTextRenderer icons;

   // ZenFeiyu (master) UI typefaces.
   public static CustomTextRenderer zenUi;
   public static CustomTextRenderer zenUiBold;
   public static CustomTextRenderer zenUiExtraBold;
   public static CustomTextRenderer poppins;
   public static CustomTextRenderer poppinsMedium;
   public static CustomTextRenderer poppinsBold;
   public static CustomTextRenderer productSans;
   public static CustomTextRenderer quicksand;
   public static CustomTextRenderer zenIcon;
   public static CustomTextRenderer material;

   private static final java.util.HashMap<String, CustomTextRenderer> SIZED = new java.util.HashMap<>();

   public static CustomTextRenderer sized(String name, int px, int from, int to, int textureSize, int oversample) {
      String key = name + '@' + px + ':' + from + '-' + to + '/' + textureSize + '/' + oversample;
      return SIZED.computeIfAbsent(key, k -> new CustomTextRenderer(name, px, from, to, textureSize, oversample));
   }

   public static void loadFonts() throws IOException, FontFormatException {
      opensans = new CustomTextRenderer("opensans", 32, 0, 255, 512);
      harmony = new CustomTextRenderer("harmony", 32, 0, 65535, 16384);
      icons = new CustomTextRenderer("icon", 32, 59648, 59652, 512);

      zenUi = new CustomTextRenderer("axiforma_regular", 32, 0, 255, 1024);
      zenUiBold = new CustomTextRenderer("axiforma_bold", 32, 0, 255, 1024);
      zenUiExtraBold = new CustomTextRenderer("axiforma_extrabold", 32, 0, 255, 1024);
      poppins = new CustomTextRenderer("Poppins-Regular", 32, 0, 255, 512);
      poppinsMedium = new CustomTextRenderer("Poppins-Medium", 32, 0, 255, 512);
      poppinsBold = new CustomTextRenderer("Poppins-Bold", 32, 0, 255, 512);
      productSans = new CustomTextRenderer("product_sans_regular", 32, 0, 255, 512);
      quicksand = new CustomTextRenderer("quicksand", 32, 0, 255, 512);
      zenIcon = new CustomTextRenderer("zenicon-Regular", 32, 0, 255, 512);
      // Material Icons live in the Private Use Area; pack the whole block at 24px.
      material = new CustomTextRenderer("MaterialIcons-Regular", 24, 0xE000, 0xEFFF, 2048, 1);
   }
}
