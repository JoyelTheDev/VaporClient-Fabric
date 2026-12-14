package xyz.lpvproject.vapor.features.move;

import com.mojang.datafixers.util.Pair;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.phys.Vec3;
import xyz.lpvproject.vapor.features.Feature;
import xyz.lpvproject.vapor.features.helper.PositionHelper;
import xyz.lpvproject.vapor.features.settings.type.ModeSetting;
import xyz.lpvproject.vapor.system.event.VaporEvent;
import xyz.lpvproject.vapor.system.event.impl.MotionEventPre;

public class NoFall extends Feature {
   public final ModeSetting bypassMode = new ModeSetting("Bypass", new String[]{"Vanilla", "Vulcan"}, (Pair)null);
   int step;

   public NoFall() {
      super("NoFall", "Prevent fall damage", Feature.Category.MOVEMENT, true);
   }

   protected void onEnable() {
      this.step = 0;
   }

   protected void onDisable() {
   }

   public void onEvent(VaporEvent event) {
      Minecraft mc = this.mc();
      LocalPlayer player = mc.player;
      if (player != null) {
         ClientPacketListener connection = player.connection;
         Vec3 motion = player.getDeltaMovement();
         float fallDistance = player.fallDistance;
         if (!((Flight)this.client().getFeatureManager().getFeature(Flight.class)).isEnabled()) {
            switch (this.bypassMode.get()) {
               case "Vanilla":
                  switch (event.type) {
                     case MOTION_PRE:
                        if (!(fallDistance < 3.0F)) {
                           ((MotionEventPre)event).setGround(true);
                           player.resetFallDistance();
                        }

                        return;
                     default:
                        return;
                  }
               case "Vulcan":
                  switch (event.type) {
                     case MOTION_PRE:
                        if (!(fallDistance < 2.6F)) {
                           MotionEventPre motionEvent = (MotionEventPre)event;
                           Vec3 position = motionEvent.getPos();
                           double x = position.x;
                           double y = position.y;
                           double z = position.z;
                           double motionX = motion.x;
                           double motionZ = motion.z;
                           ++this.step;
                           switch (this.step) {
                              case 1:
                                 player.lerpMotion(motionX, (double)0.0F, motionZ);
                                 player.setPos(x, PositionHelper.getMathHeight(PositionHelper.Face.DOWN, y, (double)0.25F), z);
                                 break;
                              case 2:
                                 player.lerpMotion(motionX, -0.127000002, motionZ);
                                 motionEvent.setGround(true);
                                 break;
                              case 3:
                                 connection.getConnection().send(new ServerboundMovePlayerPacket.StatusOnly(false));
                                 player.lerpMotion(motion.x, -0.187000003, motion.z);
                                 player.resetFallDistance();
                                 this.step = 0;
                           }
                        }
                  }
            }

         }
      }
   }
}
