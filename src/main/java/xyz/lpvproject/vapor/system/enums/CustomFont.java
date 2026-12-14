package xyz.lpvproject.vapor.system.enums;

import java.lang.reflect.Field;
import net.minecraft.resources.ResourceLocation;
import xyz.lpvproject.vapor.system.FontManager;
import xyz.lpvproject.vapor.system.font.FontFamily;
import xyz.lpvproject.vapor.system.font.FontShader;

public enum CustomFont {
   SANS,
   SF_REGULAR,
   HELVETICA_BLACK,
   ARIAL_MEDIUM,
   BAHNSCHRIFT,
   SEGOE_UI_SEMIBOLD,
   SEGOE_UI_REGULAR;

   public FontShader S10;
   public FontShader S11;
   public FontShader S12;
   public FontShader S13;
   public FontShader S14;
   public FontShader S15;
   public FontShader S16;
   public FontShader S17;
   public FontShader S18;
   public FontShader S19;
   public FontShader S20;
   public FontShader S21;
   public FontShader S22;
   public FontShader S23;
   public FontShader S24;
   public FontShader S25;
   public FontShader S26;
   public FontShader S27;
   public FontShader S28;
   public FontShader S29;
   public FontShader S30;
   public FontShader S31;
   public FontShader S32;
   public FontShader S33;
   public FontShader S34;
   public FontShader S35;
   public FontShader S36;
   public FontShader S37;
   public FontShader S38;
   public FontShader S39;
   public FontShader S40;

   private CustomFont() {
      FontFamily family = FontManager.getFontFamily(new ResourceLocation("vapor", "textures/font/" + this.name().toLowerCase() + ".ttf"));

      for(Field field : CustomFont.class.getDeclaredFields()) {
         if (field.getType() == FontShader.class) {
            try {
               field.set(this, family.ofSize((float)Integer.parseInt(field.getName().substring(1))));
            } catch (Exception improbable) {
               improbable.printStackTrace();
            }
         }
      }
   }
}
