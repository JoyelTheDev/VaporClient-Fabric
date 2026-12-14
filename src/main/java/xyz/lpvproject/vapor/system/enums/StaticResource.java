package xyz.lpvproject.vapor.system.enums;

import net.minecraft.resources.ResourceLocation;

public enum StaticResource {
   CLIENT_LOGO("title/logo.png"),
   COMBAT_LOGO("clickgui/combat.png"),
   MOVEMENT_LOGO("clickgui/movement.png"),
   RENDER_LOGO("clickgui/render.png"),
   EXPLOIT_LOGO("clickgui/exploit.png"),
   BUTTON_SPHERE("clickgui/widgets/button_sphere.png"),
   BOOLEAN_SETTING_CHECK("clickgui/widgets/settings/boolean_check.png"),
   AR_WATERMARK("title/wm.png"),
   BUTTON_CONTAINER("title/roundrect.png"),
   ALTMANAGER_BUTTON("title/altmanager.png"),
   TITLE_BACKGROUND("title/bg.png"),
   BIG_RECT("alt/rectangle.png"),
   REMOVE_RECT("alt/remove.png"),
   CRACKED("alt/cracked.png"),
   CRACKED_ALT("alt/cracked_alt.png"),
   MICROSOFT("alt/premium.png"),
   UNKNOWN_ALT("alt/unknown_alt.png");

   final ResourceLocation resource;

   private StaticResource(String location) {
      this.resource = new ResourceLocation("vapor", "textures/" + location);
   }

   public ResourceLocation getResource() {
      return this.resource;
   }

   // $FF: synthetic method
   private static StaticResource[] $values() {
      return new StaticResource[]{CLIENT_LOGO, COMBAT_LOGO, MOVEMENT_LOGO, RENDER_LOGO, EXPLOIT_LOGO, BUTTON_SPHERE, BOOLEAN_SETTING_CHECK, AR_WATERMARK, BUTTON_CONTAINER, ALTMANAGER_BUTTON, TITLE_BACKGROUND, BIG_RECT, REMOVE_RECT, CRACKED, CRACKED_ALT, MICROSOFT, UNKNOWN_ALT};
   }
}
