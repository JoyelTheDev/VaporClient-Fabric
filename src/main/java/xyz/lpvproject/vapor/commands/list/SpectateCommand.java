package xyz.lpvproject.vapor.commands.list;

import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.protocol.game.ServerboundTeleportToEntityPacket;
import xyz.lpvproject.vapor.commands.VaporCommand;
import xyz.lpvproject.vapor.features.helper.UUIDHelper;
import xyz.lpvproject.vapor.system.CommandManager;
import xyz.lpvproject.vapor.system.enums.EventType;
import xyz.lpvproject.vapor.system.event.impl.TeleportEvent;

public class SpectateCommand extends VaporCommand {
   public SpectateCommand() {
      super("Spectator mode exploit (teleport)");
   }

   public void run(String cmd, String[] args) throws Exception {
      Minecraft mc = this.mc();
      if (!mc.player.isSpectator()) {
         this.alert("You need to be in spectator mode!");
      } else if (args.length < 2) {
         this.alert("Usage: " + CommandManager.commandMarker + cmd + " <player-name> <offline-mode>...");
      } else {
         String target = args[0];
         boolean offline = Boolean.parseBoolean(args[1]);
         UUID uuid;
         if (!offline) {
            PlayerInfo playerInfo = mc.getConnection().getPlayerInfo(target);
            if (playerInfo == null) {
               this.alert("The chosen player is not online!");
               return;
            }

            uuid = playerInfo.getProfile().getId();
         } else {
            if (args.length < 3) {
               this.alert("Usage: " + CommandManager.commandMarker + cmd + " <player-name> <offline-mode> <premium-uuid>");
               return;
            }

            boolean premium = Boolean.parseBoolean(args[2]);
            if (premium) {
               uuid = UUIDHelper.parseUUID(UUIDHelper.retrieveUUIDFromName(target, true));
            } else {
               uuid = UUIDUtil.createOfflinePlayerUUID(target);
            }
         }

         if (uuid == null) {
            this.alert("Failed to parse player uuid!");
         } else {
            mc.getConnection().send(new ServerboundTeleportToEntityPacket(uuid));
            this.alert("Requested teleport...");
            this.registerEventFutureTask(EventType.TELEPORT, (event) -> {
               TeleportEvent teleport = (TeleportEvent)event;
               this.alert("Teleport accepted §8| §aLocation=[%s, %s, %s]".formatted(teleport.x, teleport.y, teleport.z));
               return true;
            }, 40, () -> this.alert("Teleport was not accepted"));
         }
      }
   }
}
