package xyz.lpvproject.vapor.system.event.impl;

import xyz.lpvproject.vapor.system.enums.EventType;
import xyz.lpvproject.vapor.system.event.VaporEvent;

public class KeyboardEvent extends VaporEvent {
   final int keyCode;

   public KeyboardEvent(int keyCode) {
      super(EventType.KEYBOARD);
      this.keyCode = keyCode;
   }

   public boolean isAsync() {
      return false;
   }

   public int getKeyCode() {
      return this.keyCode;
   }
}
