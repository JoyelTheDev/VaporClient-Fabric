package xyz.lpvproject.vapor.system.event.impl;

import xyz.lpvproject.vapor.system.enums.EventType;
import xyz.lpvproject.vapor.system.event.VaporEvent;

public class KillauraEvent extends VaporEvent {
   public KillauraEvent() {
      super(EventType.KILLAURA);
   }

   public boolean isAsync() {
      return false;
   }
}
