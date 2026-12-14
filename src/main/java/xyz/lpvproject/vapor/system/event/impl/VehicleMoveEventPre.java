package xyz.lpvproject.vapor.system.event.impl;

import xyz.lpvproject.vapor.system.enums.EventType;
import xyz.lpvproject.vapor.system.event.VaporEvent;

public class VehicleMoveEventPre extends VaporEvent {
   public VehicleMoveEventPre() {
      super(EventType.VEHICLE_MOVE_PRE);
   }

   public boolean isAsync() {
      return false;
   }
}
