package xyz.lpvproject.vapor.commands.list;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.level.GameType;
import xyz.lpvproject.vapor.commands.VaporCommand;
import xyz.lpvproject.vapor.system.CommandManager;

public class GamemodeCommand extends VaporCommand {
   public GamemodeCommand() {
      super("Clientside gamemode");
   }

   public void run(String cmd, String[] args) throws Exception {
      if (args.length == 0) {
         this.alert("Usage: " + CommandManager.commandMarker + cmd + " 0/1/2/3");
      } else {
         try {
            Minecraft mc = this.mc();
            MultiPlayerGameMode gm = mc.gameMode;
            switch (Integer.parseInt(args[0])) {
               case 0 -> gm.setLocalMode(GameType.SURVIVAL);
               case 1 -> gm.setLocalMode(GameType.CREATIVE);
               case 2 -> gm.setLocalMode(GameType.ADVENTURE);
               case 3 -> gm.setLocalMode(GameType.SPECTATOR);
               default -> throw new NumberFormatException();
            }

            this.alert("Gamemode changed!");
         } catch (NumberFormatException var5) {
            this.alert("Invalid gamemode");
         }

      }
   }
}
