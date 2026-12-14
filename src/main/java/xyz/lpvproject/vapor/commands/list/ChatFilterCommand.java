package xyz.lpvproject.vapor.commands.list;

import xyz.lpvproject.vapor.commands.VaporCommand;
import xyz.lpvproject.vapor.features.helper.exploit.ChatFilter;
import xyz.lpvproject.vapor.system.CommandManager;

public class ChatFilterCommand extends VaporCommand {
   public ChatFilterCommand() {
      super("Chat filter command setup");
   }

   public void run(String cmd, String[] args) throws Exception {
      if (args.length == 0) {
         this.alert("Usage: " + CommandManager.commandMarker + cmd + " toggle/add/clear/debug");
      } else {
         ChatFilter filter = (ChatFilter)this.client().getFeatureManager().getFeature(ChatFilter.class);
         switch (args[0]) {
            case "toggle":
               filter.toggle();
               this.alert("Toggled chat filter (" + filter.isEnabled() + ")");
               break;
            case "add":
               if (args.length < 3) {
                  this.alert("Usage: " + CommandManager.commandMarker + cmd + " add/remove specific/generic <arg>");
               } else {
                  String f = args[2];
                  switch (args[1]) {
                     case "specific":
                        filter.addSpecificFilter(f);
                        return;
                     case "generic":
                        try {
                           int fInt = Integer.parseInt(f);
                           filter.addGenericFilter(fInt);
                           this.alert("Added");
                        } catch (NumberFormatException var10) {
                           this.alert("Invalid number!");
                        }

                        return;
                     default:
                        this.alert("Invalid type");
                  }
               }
               break;
            case "clear":
               this.alert("Cleared all filters.");
               filter.clear();
               break;
            case "debug":
               filter.toggleDebugMode();
               break;
            default:
               this.alert("Invalid command.");
         }

      }
   }
}
