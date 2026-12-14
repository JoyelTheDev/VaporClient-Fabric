package xyz.lpvproject.vapor.commands.list;

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import java.io.IOException;
import java.net.Socket;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import xyz.lpvproject.vapor.commands.VaporCommand;
import xyz.lpvproject.vapor.features.exploit.advanced.HypixelCrasher;
import xyz.lpvproject.vapor.features.helper.exploit.CustomChannelListener;

public class ScanCommand extends VaporCommand {
   final ExecutorService scanExecutor = Executors.newSingleThreadExecutor();
   boolean scanning = false;

   public ScanCommand() {
      super("Search server vulnerability");
   }

   public void run(String cmd, String[] args) {
      if (this.mc().hasSingleplayerServer()) {
         this.alert("Cannot scan while singleplayer");
      } else if (this.scanning) {
         this.alert("§7Scan is already running, please wait");
      } else {
         this.scanning = true;
         this.alert("§7Scanning... (wait some seconds)");
         this.scanExecutor.execute(() -> {
            try {
               Minecraft mc = this.mc();
               String serverIp = mc.getCurrentServer().ip;
               String serverBrand = mc.player.getServerBrand();
               boolean isReverseProxy = !this.isPortOpen(serverIp, 22);
               ProtocolVersion protocol = this.protocol();
               Set<String> channels = ((CustomChannelListener)this.client().getFeatureManager().getFeature(CustomChannelListener.class)).getCurrentRegisteredChannels();
               int secureExploit = 0;
               StringBuilder result = new StringBuilder();
               result.append("\n\n\n§c§lSERVER SCAN RESULT\n");
               result.append("§4Server Info:\n");
               result.append("§7 • IP: §4").append(serverIp).append("\n");
               result.append("§7 • Brand: §4").append(serverBrand).append("\n");
               result.append("§7 • Reverse Proxy Detected: §4").append(isReverseProxy ? "§aYes" : "§cNo").append("\n");
               result.append("\n§8-------------------------------------\n");
               result.append("§4Critical Vulnerabilities:\n");

               for(String channel : channels) {
                  if ("purpur:beehive_c2s".equalsIgnoreCase(channel)) {
                     if (secureExploit == 0) {
                        result.append("\n");
                     }

                     ++secureExploit;
                     result.append("§7 • §cModerCrasher §7(Purpur)\n");
                  }

                  if (secureExploit != 0) {
                     result.append("\n");
                  }
               }

               if (this.isConnectedToHypixel()) {
                  result.append("§7 • §cHypixelCrasher\n");
                  ++secureExploit;
               }

               if (serverBrand.toLowerCase().contains("forge")) {
                  ++secureExploit;
                  result.append("§7 • §cChunkLoadCrasher §7(InteractBlock)\n");
               }

               if (HypixelCrasher.isConnectedToHypixel()) {
                  ++secureExploit;
                  result.append("§7 • §bHypixelCrasher\n");
               }

               result.append("§7Total Critical Vulnerabilities Found: §f").append(secureExploit).append("\n");
               result.append("§8-------------------------------------\n");
               result.append("§4Potentials Vulnerabilities:\n");
               int potentialsVulnerabilities = 0;
               if (protocol.betweenInclusive(ProtocolVersion.v1_8, ProtocolVersion.v1_13_2)) {
                  potentialsVulnerabilities += 2;
                  result.append("§7 • §cBasicBookCrasher\n");
                  result.append("§7 • §cAdvancedBookCrasher\n");
                  if (channels.stream().allMatch((channelx) -> channelx.equalsIgnoreCase("wecui"))) {
                     result.append("§7 • §cBasicPluginCrasher §7(FAWE)\n");
                     ++potentialsVulnerabilities;
                  }

                  if (channels.stream().allMatch((channelx) -> channelx.toLowerCase().startsWith("worldedit"))) {
                     result.append("§7 • §cBasicPluginCrasher §7(WorldEdit)\n");
                     ++potentialsVulnerabilities;
                  }
               }

               if (protocol.newerThan(ProtocolVersion.v1_13_2)) {
                  ++potentialsVulnerabilities;
                  result.append("§7 • §cModernCrasher\n");
                  if (serverBrand.toLowerCase().contains("spigot")) {
                     result.append("§7 • §cChunkLoadCrasher §7(InteractBlock)\n");
                     ++potentialsVulnerabilities;
                  }
               }

               result.append("§7Total Potentials Vulnerabilities Found: §f").append(potentialsVulnerabilities).append("\n");
               result.append("§8-------------------------------------\n");
               this.alert(result.toString(), false);
            } catch (Exception e) {
               this.alert("§cError during scanning: " + e.getMessage(), true);
            }

            this.scanning = false;
         });
      }
   }

   private boolean isConnectedToHypixel() {
      ServerData data = Minecraft.getInstance().getCurrentServer();
      if (data != null && !data.isLan()) {
         String ip = data.ip;
         return ip.equals("hypixel.net") || ip.endsWith(".hypixel.net");
      } else {
         return false;
      }
   }

   boolean isPortOpen(String host, int port) {
      try {
         Socket socket = new Socket(host, port);

         boolean var4;
         try {
            socket.setSoTimeout(1000);
            var4 = true;
         } catch (Throwable var7) {
            try {
               socket.close();
            } catch (Throwable var6) {
               var7.addSuppressed(var6);
            }

            throw var7;
         }

         socket.close();
         return var4;
      } catch (IOException var8) {
         return false;
      }
   }
}
