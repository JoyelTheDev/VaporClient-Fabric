package xyz.lpvproject.vapor.features.combat;

import com.mojang.datafixers.util.Pair;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action;
import xyz.lpvproject.vapor.features.Feature;
import xyz.lpvproject.vapor.features.settings.type.ModeSetting;
import xyz.lpvproject.vapor.system.enums.EventType;
import xyz.lpvproject.vapor.system.event.VaporEvent;
import xyz.lpvproject.vapor.system.event.impl.PacketOutgoingEvent;

public class Disabler extends Feature {
   public final ModeSetting bypassMode = new ModeSetting("Mode", new String[]{"Vulcan strafe"}, (Pair)null);

   public Disabler() {
      super("Disabler", "Disables some anticheat checks", Feature.Category.COMBAT, true);
   }

   protected void onEnable() {
      Minecraft mc = this.mc();
      LocalPlayer player = mc.player;
      ClientPacketListener connection = player.connection;
      switch (this.bypassMode.get()) {
         case "Vulcan strafe":
            connection.getConnection().send(new ServerboundPlayerCommandPacket(player, Action.STOP_SPRINTING));
         default:
      }
   }

   protected void onDisable() {
   }

   public void onEvent(VaporEvent event) {
      switch (this.bypassMode.get()) {
         case "Vulcan strafe":
            if (event.type == EventType.PACKET_OUT) {
               PacketOutgoingEvent packetEvent = (PacketOutgoingEvent)event;
               Packet<?> packet = packetEvent.getPacket();
               if (packet instanceof ServerboundPlayerCommandPacket) {
                  ServerboundPlayerCommandPacket.Action action = ((ServerboundPlayerCommandPacket)packet).getAction();
                  packetEvent.setCancelled(action == Action.START_SPRINTING || action == Action.STOP_SPRINTING);
               }
            }
         default:
      }
   }
}
