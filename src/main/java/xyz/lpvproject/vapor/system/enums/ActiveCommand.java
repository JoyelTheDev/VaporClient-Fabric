package xyz.lpvproject.vapor.system.enums;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import xyz.lpvproject.vapor.commands.VaporCommand;
import xyz.lpvproject.vapor.commands.list.BindCommand;
import xyz.lpvproject.vapor.commands.list.ChatFilterCommand;
import xyz.lpvproject.vapor.commands.list.GamemodeCommand;
import xyz.lpvproject.vapor.commands.list.HelpCommand;
import xyz.lpvproject.vapor.commands.list.MethodsCommand;
import xyz.lpvproject.vapor.commands.list.ScanCommand;
import xyz.lpvproject.vapor.commands.list.SpectateCommand;
import xyz.lpvproject.vapor.commands.list.explutil.SearchCommand;

public enum ActiveCommand {
   HELP_CMD(new HelpCommand(), new String[]{"help", "h"}),
   BIND_CMD(new BindCommand(), new String[]{"bind"}),
   CHAT_FILTER_CMD(new ChatFilterCommand(), new String[]{"chatfilter", "filter"}),
   SPECTATE_CMD(new SpectateCommand(), new String[]{"spectate", "spect"}),
   GAMEMODE_CMD(new GamemodeCommand(), new String[]{"gamemode", "gm"}),
   SEARCH_CMD(new SearchCommand(), new String[]{"search"}),
   SCAN_CMD(new ScanCommand(), new String[]{"scan", "detect"}),
   METHODS_COMMAND(new MethodsCommand(), new String[]{"methods", "wiki"});

   final List<String> aliases;
   final VaporCommand instance;

   private ActiveCommand(VaporCommand instance, String... aliases) {
      this.instance = instance;
      this.aliases = (List)Arrays.stream(aliases).collect(Collectors.toList());
   }

   public List<String> getAliases() {
      return this.aliases;
   }

   public VaporCommand getInstance() {
      return this.instance;
   }

   // $FF: synthetic method
   private static ActiveCommand[] $values() {
      return new ActiveCommand[]{HELP_CMD, BIND_CMD, CHAT_FILTER_CMD, SPECTATE_CMD, GAMEMODE_CMD, SEARCH_CMD, SCAN_CMD, METHODS_COMMAND};
   }
}
