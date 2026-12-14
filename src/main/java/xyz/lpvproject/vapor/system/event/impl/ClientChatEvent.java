package xyz.lpvproject.vapor.system.event.impl;

import xyz.lpvproject.vapor.system.enums.EventType;
import xyz.lpvproject.vapor.system.event.VaporEvent;

public class ClientChatEvent extends VaporEvent {
   final String message;

   public ClientChatEvent(String message) {
      super(EventType.CLIENT_CHAT);
      this.message = message;
   }

   public boolean isAsync() {
      return false;
   }

   public String getMessage() {
      return this.message;
   }
}
