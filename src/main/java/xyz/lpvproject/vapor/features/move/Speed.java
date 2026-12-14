package xyz.lpvproject.vapor.features.move;

import com.mojang.datafixers.util.Pair;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import xyz.lpvproject.vapor.features.Feature;
import xyz.lpvproject.vapor.features.helper.MotionHelper;
import xyz.lpvproject.vapor.features.settings.type.BooleanSetting;
import xyz.lpvproject.vapor.features.settings.type.ModeSetting;
import xyz.lpvproject.vapor.features.settings.type.SliderSetting;
import xyz.lpvproject.vapor.system.enums.EventType;
import xyz.lpvproject.vapor.system.event.VaporEvent;
import xyz.lpvproject.vapor.system.event.impl.MotionEventPre;

public class Speed extends Feature {
   public final ModeSetting bypass = new ModeSetting("Bypass mode", new String[]{"Vanilla", "Vulcan"}, (Pair)null);
   public final ModeSetting vanillaOptions;
   public final SliderSetting vanillaSpeed;
   public final BooleanSetting hopJump;
   public final SliderSetting hopMotionY;
   public final SliderSetting timerSpeed;
   int step;
   boolean takenVelocity;
   boolean vulcanSwitch;

   public Speed() {
      super("Speed", "Move faster", Feature.Category.MOVEMENT, true);
      this.vanillaOptions = new ModeSetting("Vanilla mode", new String[]{"Ground", "Hop", "Timer"}, this.bypass, false, new String[]{"Vanilla"});
      this.vanillaSpeed = new SliderSetting("Speed", 0.6, 0.01, 10, 0.01, this.vanillaOptions, false, new String[]{"Ground", "Hop"});
      this.hopJump = new BooleanSetting("Default jump", false, this.vanillaOptions, false, new String[]{"Hop"});
      this.hopMotionY = new SliderSetting("Y motion", 0.4, 0.01, 0.6, 0.01, Pair.of(this.hopJump, false));
      this.timerSpeed = new SliderSetting("Timer", 2, 1, 10, 0.1, this.vanillaOptions, false, new String[]{"Timer"});
   }

   protected void onEnable() {
      this.step = 0;
      this.vulcanSwitch = false;
      this.takenVelocity = false;
   }

   protected void onDisable() {
      Minecraft mc = this.mc();
      LocalPlayer player = mc.player;
      Vec3 motion = player.getDeltaMovement();
      switch (this.bypass.get()) {
         case "Vanilla":
            mc.timer.msPerTick = 50.0F;
         case "Vulcan":
            player.lerpMotion(motion.x, -0.07, motion.z);
            MotionHelper.setMotionSpeed(player, 0.2);
         default:
      }
   }

   public void onEvent(VaporEvent event) {
      Minecraft mc = this.mc();
      LocalPlayer player = mc.player;
      if (player != null) {
         if (!((Flight)this.client().getFeatureManager().getFeature(Flight.class)).isEnabled()) {
            Vec3 motion = player.getDeltaMovement();
            boolean inputTriggered = player.input.forwardImpulse != 0.0F || player.input.leftImpulse != 0.0F;
            switch (this.bypass.get()) {
               case "Vanilla":
                  if (event.type == EventType.MOTION_PRE && inputTriggered) {
                     double speed = this.vanillaSpeed.get().doubleValue();
                     switch (this.vanillaOptions.get()) {
                        case "Ground":
                           MotionHelper.setMotionSpeed(player, player.isOnGround() ? speed : 0.2);
                           break;
                        case "Hop":
                           if (player.isOnGround()) {
                              if (this.hopJump.get()) {
                                 player.jumpFromGround();
                              } else {
                                 player.setDeltaMovement(motion.x, this.hopMotionY.get().doubleValue(), motion.z);
                              }
                           }

                           MotionHelper.setMotionSpeed(player, speed);
                           break;
                        case "Timer":
                           mc.timer.msPerTick = 50.0F / this.timerSpeed.get().floatValue();
                     }
                  }
                  break;
               case "Vulcan":
                  switch (event.type) {
                     case MOTION_PRE:
                        if (inputTriggered) {
                           MotionEventPre motionEvent = (MotionEventPre)event;
                           if (player.isOnGround()) {
                              this.step = 0;
                           }

                           ++this.step;
                           double speed = 0.3;
                           switch (this.step) {
                              case 1:
                                 player.setDeltaMovement(motion.x, 0.151, motion.z);
                                 break;
                              case 2:
                                 player.setDeltaMovement(motion.x, 0.0681, motion.z);
                                 speed = 0.34;
                                 break;
                              case 3:
                                 player.setDeltaMovement(motion.x, -0.07, motion.z);
                                 speed = 0.59;
                           }

                           if (this.step < 5) {
                              MotionHelper.setMotionSpeed(player, speed);
                           }

                           motionEvent.setGround(this.step < 4 || motionEvent.getGround());
                        }
                        break;
                     case VELOCITY:
                        if (!event.isCancelled()) {
                           this.takenVelocity = true;
                        }
                        break;
                     case JUMP:
                        event.setCancelled(true);
                  }
            }

         }
      }
   }
}
