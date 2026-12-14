package xyz.lpvproject.vapor.system.event.impl;

import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import xyz.lpvproject.vapor.system.enums.EventType;
import xyz.lpvproject.vapor.system.event.VaporEvent;
import xyz.lpvproject.vapor.system.math.Vector2f;

public class MotionEventPre extends VaporEvent {
   Vec3 pos;
   Vector2f look;
   boolean ground;
   @Nullable ServerboundMovePlayerPacket packet;

   public MotionEventPre(Vec3 pos, Vector2f look, boolean ground) {
      super(EventType.MOTION_PRE);
      this.pos = pos;
      this.look = look;
      this.ground = ground;
   }

   public Vec3 getPos() {
      return this.pos;
   }

   public void setPos(double x, double y, double z) {
      this.pos = new Vec3(x, y, z);
   }

   public Vector2f getLook() {
      return this.look;
   }

   public ServerboundMovePlayerPacket getPacket() {
      return this.packet;
   }

   public void forcePacket(ServerboundMovePlayerPacket packet) {
      this.packet = packet;
   }

   public boolean getGround() {
      return this.ground;
   }

   public void setGround(boolean state) {
      this.ground = state;
   }

   public boolean isAsync() {
      return false;
   }
}
