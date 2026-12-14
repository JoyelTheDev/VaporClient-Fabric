package xyz.lpvproject.vapor.system.event.impl;

import net.minecraft.world.phys.Vec3;
import xyz.lpvproject.vapor.system.enums.EventType;
import xyz.lpvproject.vapor.system.event.VaporEvent;
import xyz.lpvproject.vapor.system.math.Vector2f;

public class MotionEventPost extends VaporEvent {
   Vec3 lastPos;
   Vector2f lastLook;
   boolean lastGround;

   public MotionEventPost(Vec3 lastPos, Vector2f lastLook, boolean lastGround) {
      super(EventType.MOTION_POST);
      this.lastPos = lastPos;
      this.lastLook = lastLook;
      this.lastGround = lastGround;
   }

   public Vec3 getLastPos() {
      return this.lastPos;
   }

   public Vector2f getLastLook() {
      return this.lastLook;
   }

   public boolean getLastGround() {
      return this.lastGround;
   }

   public boolean isAsync() {
      return false;
   }
}
