package xyz.lpvproject.vapor.system.event.impl;

import xyz.lpvproject.vapor.system.enums.EventType;
import xyz.lpvproject.vapor.system.event.VaporEvent;

public class SystemChatEvent extends VaporEvent {
   final String message;

   public SystemChatEvent(String message) {
      super(EventType.SYSTEM_CHAT);
      this.message = message;
   }

   public boolean isAsync() {
      return false;
   }

   public String getMessage() {
      return this.message;
   }
}
