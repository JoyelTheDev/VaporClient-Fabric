package xyz.lpvproject.vapor.commands.list;

import com.mojang.blaze3d.platform.InputConstants;
import xyz.lpvproject.vapor.commands.VaporCommand;
import xyz.lpvproject.vapor.features.Feature;
import xyz.lpvproject.vapor.features.FeatureUtil;
import xyz.lpvproject.vapor.system.CommandManager;

public class BindCommand extends VaporCommand {
   public BindCommand() {
      super("Bind modules");
   }

   public void run(String cmd, String[] args) throws Exception {
      if (args.length < 2) {
         this.alert("Usage: " + CommandManager.commandMarker + cmd + " <module> <key>");
      } else {
         String module = args[0];
         String key = args[1];
         Feature feature = this.client().getFeatureManager().getModuleByName(module, false);
         if (feature != null && !(feature instanceof FeatureUtil)) {
            int extractedKey;
            try {
               InputConstants.Key input = InputConstants.getKey("key.keyboard." + key.toLowerCase());
               extractedKey = input.getValue();
            } catch (IllegalArgumentException var11) {
               String oldKey = key;
               String var10000;
               switch (key.toLowerCase()) {
                  case "," -> var10000 = "comma";
                  case "-" -> var10000 = "minus";
                  case "." -> var10000 = "period";
                  case "lalt" -> var10000 = "left.alt";
                  case "lctrl" -> var10000 = "left.control";
                  case "lshift" -> var10000 = "left.shift";
                  case "ralt" -> var10000 = "right.alt";
                  case "rctrl" -> var10000 = "right.control";
                  case "rshift" -> var10000 = "right.shift";
                  default -> var10000 = null;
               }

               key = var10000;
               if (key == null) {
                  this.alert("Unknown keybind '" + oldKey + "'");
                  return;
               }

               extractedKey = InputConstants.getKey("key.keyboard." + key.toLowerCase()).getValue();
               key = oldKey;
            }

            feature.bind(extractedKey);
            String var10001 = feature.getName();
            this.alert("Successfully bound " + var10001 + " to " + key.toUpperCase());
         } else {
            this.alert("Found no module with name '" + module + "'");
         }
      }
   }
}
