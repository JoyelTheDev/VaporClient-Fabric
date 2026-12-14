package xyz.lpvproject.vapor.features.move;

import com.mojang.datafixers.util.Pair;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import xyz.lpvproject.vapor.features.Feature;
import xyz.lpvproject.vapor.features.settings.type.BooleanSetting;
import xyz.lpvproject.vapor.system.enums.EventType;
import xyz.lpvproject.vapor.system.event.VaporEvent;

public class Sprint extends Feature {
   public final BooleanSetting multiDir = new BooleanSetting("Multi direction", true, (Pair)null);
   public final BooleanSetting foodBypass = new BooleanSetting("Bypass food", false, (Pair)null);

   public Sprint() {
      super("Sprint", "Sprint automatically", Feature.Category.MOVEMENT, true);
   }

   protected void onEnable() {
   }

   protected void onDisable() {
   }

   public void onEvent(VaporEvent event) {
      if (event.type == EventType.MOTION_PRE) {
         Minecraft minecraft = this.mc();
         LocalPlayer player = minecraft.player;
         Input input = player.input;
         boolean go = this.multiDir.get() ? (input.forwardImpulse != 0.0F || input.leftImpulse != 0.0F) : input.up;
         boolean hungerCheck = !this.foodBypass.get() && (float)player.getFoodData().getFoodLevel() < 6.0F;
         if (go && !player.isSprinting() && !hungerCheck) {
            player.setSprinting(true);
         }

      }
   }
}
