package xyz.lpvproject.vapor.system.event.impl;

import xyz.lpvproject.vapor.system.enums.EventType;
import xyz.lpvproject.vapor.system.event.VaporEvent;

public class PlayerPhysicsEvent extends VaporEvent {
   public PlayerPhysicsEvent() {
      super(EventType.PLAYER_PHYSICS);
   }

   public boolean isAsync() {
      return false;
   }
}
