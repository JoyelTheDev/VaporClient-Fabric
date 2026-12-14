package xyz.lpvproject.vapor.features.combat;

import com.mojang.datafixers.util.Pair;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import xyz.lpvproject.vapor.features.Feature;
import xyz.lpvproject.vapor.features.settings.type.BooleanSetting;
import xyz.lpvproject.vapor.features.settings.type.ModeSetting;
import xyz.lpvproject.vapor.features.settings.type.SliderSetting;
import xyz.lpvproject.vapor.system.enums.EventType;
import xyz.lpvproject.vapor.system.event.VaporEvent;
import xyz.lpvproject.vapor.system.event.impl.VelocityEvent;

public class Velocity extends Feature {
   public final ModeSetting bypass = new ModeSetting("Mode", new String[]{"Edit", "Tick"}, (Pair)null);
   public final SliderSetting vPerc;
   public final SliderSetting hPerc;
   public final BooleanSetting reversed;
   public final SliderSetting cooldownTick;
   boolean takenVelocity;
   int step;

   public Velocity() {
      super("Velocity", "Allows to edit knockback when taken", Feature.Category.COMBAT, true);
      this.vPerc = new SliderSetting("Vertical", 0, 0, 100, 1, this.bypass, false, new String[]{"Edit"});
      this.hPerc = new SliderSetting("Horizontal", 0, 0, 100, 1, this.bypass, false, new String[]{"Edit"});
      this.reversed = new BooleanSetting("Reverse", false, this.bypass, false, new String[]{"Edit"});
      this.cooldownTick = new SliderSetting("Stop tick", 1, 1, 6, 1, this.bypass, false, new String[]{"Tick"});
   }

   protected void onEnable() {
      this.takenVelocity = false;
      this.step = 0;
   }

   protected void onDisable() {
   }

   public void onEvent(VaporEvent event) {
      Minecraft mc = this.mc();
      LocalPlayer player = mc.player;
      switch (this.bypass.get()) {
         case "Edit":
            if (event.type == EventType.VELOCITY) {
               VelocityEvent velocityEvent = (VelocityEvent)event;
               Vec3 vector = velocityEvent.getVelocityVector();
               double factorY = (double)this.vPerc.get().intValue() / (double)100.0F;
               double factorXZ = (double)this.hPerc.get().intValue() / (double)100.0F;
               if (factorY == (double)0.0F && factorXZ == (double)0.0F) {
                  velocityEvent.setCancelled(true);
               } else {
                  if (this.reversed.get()) {
                     factorXZ *= (double)-1.0F;
                  }

                  vector.y *= factorY;
                  vector.x *= factorXZ;
                  vector.z *= factorXZ;
               }
            }
            break;
         case "Tick":
            switch (event.type) {
               case VELOCITY:
                  this.takenVelocity = true;
                  this.step = 0;
                  break;
               case MOTION_PRE:
                  if (player.isOnGround()) {
                     this.step = this.cooldownTick.getMax().intValue();
                  } else if (this.takenVelocity) {
                     if (this.step == this.cooldownTick.get().intValue()) {
                        player.lerpMotion((double)0.0F, (double)0.0F, (double)0.0F);
                        this.takenVelocity = false;
                     }

                     ++this.step;
                  }
            }
      }

   }
}
