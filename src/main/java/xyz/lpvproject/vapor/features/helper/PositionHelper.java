package xyz.lpvproject.vapor.features.helper;

import net.minecraft.core.BlockPos;

public class PositionHelper {
   public static double getPlainHeigth(Face side, double offset) {
      return getMathHeight(side, offset, (double)1.0F);
   }

   public static double getMathHeight(Face side, double offset, double divisor) {
      switch (side) {
         case UP -> {
            return offset + divisor - offset % divisor;
         }
         case DOWN -> {
            return offset - offset % divisor;
         }
         default -> {
            return (double)-1.0F;
         }
      }
   }

   public static BlockPos getCorrectedBlockPosition(double x, double z) {
      return new BlockPos(x - (double)((int)(Double.doubleToRawLongBits(x) >>> 63)), (double)0.0F, z - (double)((int)(Double.doubleToRawLongBits(z) >>> 63)));
   }

   public static enum Face {
      UP,
      DOWN;

      // $FF: synthetic method
      private static Face[] $values() {
         return new Face[]{UP, DOWN};
      }
   }
}
