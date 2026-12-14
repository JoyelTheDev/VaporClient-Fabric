package xyz.lpvproject.vapor.commands.list;

import xyz.lpvproject.vapor.commands.VaporCommand;

public class MethodsCommand extends VaporCommand {
   StringBuilder stringBuilder;

   public MethodsCommand() {
      super("show all methods and descriptions");
   }

   public void run(String cmd, String[] args) throws Exception {
      this.stringBuilder = new StringBuilder();
      this.stringBuilder.append("\n\n");
      this.stringBuilder.append("§c§lMETHODS\n");
      this.stringBuilder.append("\n");
      this.addMethod("Vintage Method1", "Book Crasher", "1.8-1.12.2", "basic");
      this.addMethod("BasicExceptioner", "Console Spam", "1.8-1.21", "basic");
      this.addMethod("BasicPluginCrasher", "Plugins Exploits", "1.8-1.12", "basic");
      this.addMethod("Aura Method", "Netty Crasher", "1.12", "basic");
      this.addMethod("ChunkLoadCrasher", "Chunk Exploits", "1.8-1.19", "basic");
      this.addMethod("EntityCrasher", "Entity Exploits", "1.8-1.19", "basic");
      this.addMethod("ModernCrasher", "1.13-1.20 Exploits", "1.13-1.20", "basic");
      this.addMethod("Sign Exploit", "Sign Exploits", "1.8", "basic");
      this.stringBuilder.append("\n");
      this.addMethod("Vintage Method2", "Book Crasher", "1.8-1.12.2", "advanced");
      this.addMethod("Unicorn Method", "Ram Exploit", "1.8-1.12.2", "advanced");
      this.addMethod("Iterator2", "Netty Lagger", "1.8-1.21", "advanced");
      this.addMethod("Hypixel Crasher", "Main Crasher", "1.8", "advanced");
      this.stringBuilder.append("\n");
      this.addMethod("Dream Method", "Private Crashers", "1.8-1.21", "elite");
      this.alert(this.stringBuilder.toString(), false);
   }

   private void addMethod(String name, String description, String version, String planRequired) {
      this.stringBuilder.append("§4 - ");
      this.stringBuilder.append("§c").append(name).append(" §f|§7 ").append(description).append(" §f|§7 ").append("§8").append(" (").append(version).append(")").append("§f").append(" [").append(planRequired).append("]").append("\n");
   }
}
