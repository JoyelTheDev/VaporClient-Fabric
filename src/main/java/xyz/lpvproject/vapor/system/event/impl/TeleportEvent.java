package xyz.lpvproject.vapor.system.event.impl;

import xyz.lpvproject.vapor.system.enums.EventType;
import xyz.lpvproject.vapor.system.event.VaporEvent;

public class TeleportEvent extends VaporEvent {
   public double x;
   public double y;
   public double z;
   public float yaw;
   public float pitch;

   public TeleportEvent(double x, double y, double z, float yaw, float pitch) {
      super(EventType.TELEPORT);
      this.x = x;
      this.y = y;
      this.z = z;
      this.yaw = yaw;
      this.pitch = pitch;
   }

   public boolean isAsync() {
      return false;
   }
}
