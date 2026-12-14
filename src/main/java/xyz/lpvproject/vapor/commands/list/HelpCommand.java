package xyz.lpvproject.vapor.commands.list;

import java.util.Arrays;
import xyz.lpvproject.vapor.commands.VaporCommand;
import xyz.lpvproject.vapor.system.CommandManager;
import xyz.lpvproject.vapor.system.enums.ActiveCommand;

public class HelpCommand extends VaporCommand {
   public HelpCommand() {
      super("");
   }

   public void run(String cmd, String[] args) throws Exception {
      this.alert((String[])Arrays.stream(ActiveCommand.values()).filter((command) -> command != ActiveCommand.HELP_CMD).map((command) -> String.format("§r§c" + CommandManager.commandMarker + "%s §8| %s", command.getAliases().get(0), command.getInstance().getDescription())).toArray((x$0) -> new String[x$0]));
   }
}
