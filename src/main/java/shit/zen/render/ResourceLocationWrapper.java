package shit.zen.render;

import net.minecraft.resources.Identifier;

/** 1.21.11 adapter for the master {@code ResourceLocationWrapper}. */
public class ResourceLocationWrapper {
   private static final String PREFIX = "heipixel:";
   private final Identifier location;

   public ResourceLocationWrapper(String path) {
      this.location = Identifier.tryParse(PREFIX + sanitizePath(path));
   }

   public ResourceLocationWrapper(Identifier identifier) {
      this.location = Identifier.tryParse(identifier.getNamespace() + ":" + identifier.getPath());
   }

   private static String sanitizePath(String path) {
      if (path == null || path.isEmpty()) {
         return "empty";
      }
      StringBuilder builder = new StringBuilder();
      for (char c : path.toLowerCase().toCharArray()) {
         if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '/' || c == '.' || c == '_' || c == '-') {
            builder.append(c);
         }
      }
      return builder.length() == 0 ? "empty" : builder.toString();
   }

   public Identifier get() {
      return this.location;
   }
}
