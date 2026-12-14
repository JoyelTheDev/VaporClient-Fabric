package xyz.lpvproject.vapor.system.math;

public class Vector2f {
   float pitch;
   float yaw;

   public Vector2f(float pitch, float yaw) {
      this.pitch = pitch;
      this.yaw = yaw;
   }

   public float getPitch() {
      return this.pitch;
   }

   public float getYaw() {
      return this.yaw;
   }

   public void setPitch(float pitch) {
      this.pitch = pitch;
   }

   public void setYaw(float yaw) {
      this.yaw = yaw;
   }
}
