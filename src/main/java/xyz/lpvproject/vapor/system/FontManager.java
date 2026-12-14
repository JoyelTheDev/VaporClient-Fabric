package xyz.lpvproject.vapor.system;

import com.google.common.collect.Maps;
import java.awt.Font;
import java.io.InputStream;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import org.apache.commons.io.IOUtils;
import xyz.lpvproject.vapor.system.font.FontFamily;

public class FontManager {
   static final Map<ResourceLocation, FontFamily> families = Maps.newHashMap();

   public static FontFamily getFontFamily(ResourceLocation resource) {
      return families.computeIfAbsent(resource, (key) -> {
         InputStream inputStream = null;

         try {
            try {
               inputStream = Minecraft.getInstance().getResourceManager().open(resource);
            } catch (Exception ignored) {
               String cpPath = "/assets/" + resource.getNamespace() + "/" + resource.getPath();
               inputStream = FontManager.class.getResourceAsStream(cpPath);
               if (inputStream == null && "minecraft".equals(resource.getNamespace()) && resource.getPath().startsWith("vapor/")) {
                  inputStream = FontManager.class.getResourceAsStream("/assets/" + resource.getPath());
               }
            }

            if (inputStream == null) {
               throw new IllegalStateException("Font resource not found in ResourceManager or classpath: " + resource);
            }

            return new FontFamily(Font.createFont(Font.TRUETYPE_FONT, inputStream));
         } catch (Exception ex) {
            throw new RuntimeException("Unable to retrieve font stream: " + resource, ex);
         } finally {
            IOUtils.closeQuietly(inputStream);
         }
      });
   }
}
