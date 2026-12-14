package xyz.lpvproject.vapor.features.helper;

import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;

public class MotionHelper {
   public static void setMotionSpeed(LocalPlayer player, double speed) {
      Input input = player.input;
      double forward = (double)input.forwardImpulse;
      double strafe = (double)input.leftImpulse;
      double yaw = (double)player.getYRot();
      double motionX = (double)0.0F;
      double motionZ = (double)0.0F;
      if (forward != (double)0.0F || strafe != (double)0.0F) {
         if (strafe != (double)0.0F) {
            strafe = strafe > (double)0.0F ? (double)1.0F : (double)-1.0F;
         }

         if (forward != (double)0.0F) {
            if (strafe != (double)0.0F) {
               yaw += strafe > (double)0.0F ? (forward > (double)0.0F ? (double)-45.0F : (double)45.0F) : (forward > (double)0.0F ? (double)45.0F : (double)-45.0F);
            }

            strafe = (double)0.0F;
            forward = forward > (double)0.0F ? (double)1.0F : (double)-1.0F;
         }

         double cos = Math.cos(Math.toRadians(yaw + (double)90.0F));
         double sin = Math.sin(Math.toRadians(yaw + (double)90.0F));
         motionX = forward * speed * cos + strafe * speed * sin;
         motionZ = forward * speed * sin - strafe * speed * cos;
      }

      player.lerpMotion(motionX, player.getDeltaMovement().y, motionZ);
   }
}
