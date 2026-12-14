package xyz.lpvproject.vapor.system;

import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.jetbrains.annotations.Nullable;
import xyz.lpvproject.vapor.commands.VaporCommand;
import xyz.lpvproject.vapor.system.enums.ActiveCommand;

public class CommandManager {
   public static final String commandMarker = String.valueOf('.');
   final Map<List<String>, VaporCommand> installedCommands = Maps.newHashMap();

   public CommandManager() {
      for(ActiveCommand command : ActiveCommand.values()) {
         this.installedCommands.put(command.getAliases(), command.getInstance());
      }

   }

   public @Nullable Optional<VaporCommand> getCommand(String alias) {
      for(List<String> aliases : this.installedCommands.keySet()) {
         if (aliases.contains(alias)) {
            return Optional.of((VaporCommand)this.installedCommands.get(aliases));
         }
      }

      return Optional.empty();
   }

   public <T extends VaporCommand> @Nullable T getCommand(Class<T> clazz) {
      for(VaporCommand cmd : this.installedCommands.values()) {
         if (cmd.getClass() == clazz) {
            return (T)cmd;
         }
      }

      return null;
   }
}
