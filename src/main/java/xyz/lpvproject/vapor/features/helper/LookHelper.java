package xyz.lpvproject.vapor.features.helper;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class LookHelper {
   public static float[] getLivingEntityRots(LivingEntity entity, RotationType rotationType, float[] previousRots) {
      float[] rots = null;
      switch (rotationType) {
         case BASIC -> rots = vecToRots(entity.getEyePosition());
         case CENTER -> rots = calculateCenter(entity.getBoundingBox(), previousRots);
      }

      return rots;
   }

   public static float[] calculateCenter(AABB axis, float[] previousRots) {
      float[] rots = null;
      double xMin = 0.15;
      double xMax = 0.85;
      double xDist = 0.1;
      double yMin = 0.15;
      double yMax = (double)1.0F;
      double yDist = 0.1;
      double zMin = 0.15;
      double zMax = 0.85;
      double zDist = 0.1;
      double minX = axis.minX;
      double minY = axis.minY;
      double minZ = axis.minZ;

      for(double xSearch = xMin; xSearch < xMax; xSearch += xDist) {
         for(double ySearch = yMin; ySearch < yMax; ySearch += yDist) {
            for(double zSearch = zMin; zSearch < zMax; zSearch += zDist) {
               float[] rotation = vecToRots(new Vec3(minX + (axis.maxX - minX) * xSearch, minY + (axis.maxY - minY) * ySearch, minZ + (axis.maxZ - minZ) * zSearch));
               if (rots == null || getRotsDifference(previousRots, rotation) < getRotsDifference(previousRots, rots)) {
                  rots = rotation;
               }
            }
         }
      }

      return rots;
   }

   public static float[] applyGCD(float[] previousRots, float[] nextRots) {
      Minecraft mc = Minecraft.getInstance();
      float f = ((Double)mc.options.sensitivity().get()).floatValue() * 0.6F + 0.2F;
      float gcd = f * f * f * 1.2F;
      float deltaYaw = nextRots[0] - previousRots[0];
      deltaYaw -= deltaYaw % gcd;
      float deltaPitch = nextRots[1] - previousRots[1];
      deltaPitch -= deltaPitch % gcd;
      return new float[]{previousRots[0] + deltaYaw, previousRots[1] + deltaPitch};
   }

   public static float[] vecToRots(Vec3 vec) {
      Minecraft mc = Minecraft.getInstance();
      LocalPlayer player = mc.player;
      double xDiff = vec.x - player.getX();
      double yDiff = vec.y - player.getEyeY();
      double zDiff = vec.z - player.getZ();
      double dist = (double)((float)Math.sqrt(xDiff * xDiff + zDiff * zDiff));
      float yaw = (float)(Math.atan2(zDiff, xDiff) * (double)180.0F / Math.PI) - 90.0F;
      float pitch = (float)(-(Math.atan2(yDiff, dist) * (double)180.0F / Math.PI));
      return new float[]{pitch, yaw};
   }

   public static float[] limitAngleChange(float[] prevRots, float[] newRots, float limit) {
      float yawDifference = getAngleDifference(newRots[1], prevRots[1]);
      float pitchDifference = getAngleDifference(newRots[0], prevRots[0]);
      return new float[]{prevRots[0] + (pitchDifference > limit ? limit : Math.max(pitchDifference, -limit)), prevRots[1] + (yawDifference > limit ? limit : Math.max(yawDifference, -limit))};
   }

   public static float getAngleDifference(float diffX, float diffY) {
      return ((diffX - diffY) % 360.0F + 540.0F) % 360.0F - 180.0F;
   }

   public static double getRotsDifference(float[] prevRots, float[] newRots) {
      return Math.hypot((double)getAngleDifference(newRots[0], prevRots[0]), (double)(newRots[1] - prevRots[1]));
   }

   public static float[] normalizeRots(float[] rots) {
      return new float[]{rots[0] % 360.0F, rots[1] % 360.0F};
   }

   public static enum RotationType {
      BASIC,
      CENTER;

      // $FF: synthetic method
      private static RotationType[] $values() {
         return new RotationType[]{BASIC, CENTER};
      }
   }
}
