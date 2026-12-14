package xyz.lpvproject.vapor.commands.listener;

import java.util.Arrays;
import xyz.lpvproject.vapor.Client;
import xyz.lpvproject.vapor.features.FeatureUtil;
import xyz.lpvproject.vapor.system.CommandManager;
import xyz.lpvproject.vapor.system.enums.EventType;
import xyz.lpvproject.vapor.system.event.VaporEvent;
import xyz.lpvproject.vapor.system.event.impl.ClientChatEvent;

public class CommandListener extends FeatureUtil {
   public CommandListener() {
      super("CommandListener", "Listens for argon commands");
   }

   public void onEvent(VaporEvent event) {
      if (event.type == EventType.CLIENT_CHAT) {
         ClientChatEvent ccEvent = (ClientChatEvent)event;
         String message = ccEvent.getMessage();
         if (message.startsWith(CommandManager.commandMarker)) {
            String[] args = message.split(" ");
            String cmd = args[0].substring(1);
            CommandManager cmdManager = Client.INSTANCE.getCommandManager();
            cmdManager.getCommand(cmd).ifPresentOrElse((command) -> command._run(cmd, (String[])Arrays.copyOfRange(args, 1, args.length), false), () -> this.alert(String.format("Command ' %s ' does not exist!", cmd)));
            ccEvent.setCancelled(true);
         }
      }
   }
}
