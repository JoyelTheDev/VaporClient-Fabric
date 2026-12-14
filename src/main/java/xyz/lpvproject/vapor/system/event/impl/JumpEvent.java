package xyz.lpvproject.vapor.system.event.impl;

import xyz.lpvproject.vapor.system.enums.EventType;
import xyz.lpvproject.vapor.system.event.VaporEvent;

public class JumpEvent extends VaporEvent {
   public JumpEvent() {
      super(EventType.JUMP);
   }

   public boolean isAsync() {
      return false;
   }
}
