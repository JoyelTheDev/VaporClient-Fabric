package xyz.lpvproject.vapor.system.enums;

import net.minecraft.client.gui.screens.Screen;
import xyz.lpvproject.vapor.screens.ClickScreen;
import xyz.lpvproject.vapor.screens.ForgeSpoofScreen;
import xyz.lpvproject.vapor.screens.LostConnectionScreen;

public enum StaticScreen {
   CLICK_GUI_SCREEN(new ClickScreen()),
   FORGE_SCREEN(new ForgeSpoofScreen()),
   LOST_CONNECTION_SCREEN(new LostConnectionScreen());

   final Screen screen;

   private StaticScreen(Screen screen) {
      this.screen = screen;
   }

   public Screen getScreen() {
      return this.screen;
   }

   // $FF: synthetic method
   private static StaticScreen[] $values() {
      return new StaticScreen[]{CLICK_GUI_SCREEN, FORGE_SCREEN, LOST_CONNECTION_SCREEN};
   }
}
