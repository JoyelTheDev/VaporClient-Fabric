package xyz.lpvproject.vapor.system.event.impl;

import net.minecraft.world.phys.Vec3;
import xyz.lpvproject.vapor.system.enums.EventType;
import xyz.lpvproject.vapor.system.event.VaporEvent;

public class VelocityEvent extends VaporEvent {
   final Vec3 vector;

   public VelocityEvent(Vec3 vector) {
      super(EventType.VELOCITY);
      this.vector = vector;
   }

   public Vec3 getVelocityVector() {
      return this.vector;
   }

   public boolean isAsync() {
      return false;
   }
}
