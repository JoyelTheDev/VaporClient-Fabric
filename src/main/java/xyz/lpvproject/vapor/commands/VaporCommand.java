package xyz.lpvproject.vapor.commands;

import com.google.common.collect.Maps;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.Nullable;
import xyz.lpvproject.vapor.Client;
import xyz.lpvproject.vapor.system.CommandManager;
import xyz.lpvproject.vapor.system.LogManager;
import xyz.lpvproject.vapor.system.enums.EventType;
import xyz.lpvproject.vapor.system.event.VaporEvent;

public abstract class VaporCommand {
   protected final Map<String, VaporCommand> subCommands = Maps.newConcurrentMap();
   final String description;

   public VaporCommand(String description) {
      this.description = description;
   }

   public String getDescription() {
      return this.description;
   }

   public abstract void run(String var1, String[] var2) throws Exception;

   protected Client client() {
      return Client.INSTANCE;
   }

   protected void alert(String message) {
      LogManager.printChat(message, true);
   }

   protected void alert(String message, boolean prefix) {
      LogManager.printChat(message, prefix);
   }

   protected void alert(String... messages) {
      StringBuilder sb = new StringBuilder("\n");

      for(String msg : messages) {
         sb.append("§4§l* ").append(msg).append("\n");
      }

      LogManager.printChat(sb.toString(), false);
   }

   protected void debug(String message) {
      LogManager.printChat(message, false);
   }

   protected void alertHelpSubcommands(String cmd) {
      this.alert((String[])this.subCommands.keySet().stream().map((s) -> String.format("§r§b" + CommandManager.commandMarker + "%s §7%s §8| %s", cmd, s, ((VaporCommand)this.subCommands.get(s)).getDescription())).toArray((x$0) -> new String[x$0]));
   }

   protected void getCommandAndDispatch(String cmd, String[] args) {
      String subCmd = args[0];
      VaporCommand subInstance = (VaporCommand)this.subCommands.get(subCmd);
      if (subInstance == null) {
         this.alert(String.format("Command '%s %s' does not exist!", cmd, subCmd));
      } else {
         subInstance._run(cmd + " " + subCmd, args, true);
      }
   }

   public void _run(String cmd, String[] args, boolean toReduce) {
      try {
         this.run(cmd, (String[])Arrays.copyOfRange(args, toReduce ? 1 : 0, args.length));
      } catch (Exception e) {
         this.alert("Unable to run the specified command!");
         e.printStackTrace();
      }

   }

   protected void registerEventFutureTask(EventType event, Function<VaporEvent, Boolean> task) {
      this.client().getEventManager().addEventTask(event, task);
   }

   protected void registerEventFutureTask(EventType event, Function<VaporEvent, Boolean> task, int timeout, @Nullable Runnable timeoutTask) {
      this.client().getEventManager().addEventTask(event, task, timeout, timeoutTask);
   }

   protected Minecraft mc() {
      return Minecraft.getInstance();
   }

   protected ProtocolVersion protocol() {
      return this.client().getProtocolManager().getCurrentProtocol();
   }

   public Map<String, VaporCommand> getSubCommands() {
      return this.subCommands;
   }
}
