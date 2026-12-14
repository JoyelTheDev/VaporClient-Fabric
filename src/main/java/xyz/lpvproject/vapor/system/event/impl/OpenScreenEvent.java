package xyz.lpvproject.vapor.system.event.impl;

import net.minecraft.client.gui.screens.Screen;
import xyz.lpvproject.vapor.system.enums.EventType;
import xyz.lpvproject.vapor.system.event.VaporEvent;

public class OpenScreenEvent extends VaporEvent {
   final Screen screen;

   public OpenScreenEvent(Screen screen) {
      super(EventType.SCREEN_OPEN);
      this.screen = screen;
   }

   public boolean isAsync() {
      return false;
   }

   public Screen getScreen() {
      return this.screen;
   }
}
