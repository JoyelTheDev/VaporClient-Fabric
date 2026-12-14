package xyz.lpvproject.vapor.comunication.packets.clientbound;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import xyz.lpvproject.vapor.Client;
import xyz.lpvproject.vapor.comunication.packets.ClientboundPacket;
import xyz.lpvproject.vapor.comunication.packets.PacketBuf;
import xyz.lpvproject.vapor.comunication.packets.vpsbound.SBUnlockCrasherPacket;
import xyz.lpvproject.vapor.features.IProtectedCrasher;
import xyz.lpvproject.vapor.system.LogManager;

public class CBCrashPermissionResponsePacket implements ClientboundPacket {
   String[] crasherData;
   String crasherName;
   String serverIp;
   boolean access;

   public void read(PacketBuf buf) throws Exception {
      this.crasherName = buf.readUTF();
      this.serverIp = buf.readUTF();
      this.access = buf.readBoolean();
      int dataLength = buf.readByte();
      this.crasherData = new String[dataLength];

      for(int i = 0; i < dataLength; ++i) {
         this.crasherData[i] = buf.readUTF();
      }

   }

   public void handle() {
      if (SBUnlockCrasherPacket.awaitingResponse) {
         SBUnlockCrasherPacket.awaitingResponse = false;
         if (!this.access) {
            LogManager.printChat("Your crash request was refused. Are you sure the server is verified?", true);
         } else {
            ServerData server = Minecraft.getInstance().getCurrentServer();
            if (server != null && server.ip.equals(this.serverIp)) {
               ((IProtectedCrasher)Client.INSTANCE.getFeatureManager().getModuleByName(this.crasherName, false)).toggleWithData(this.crasherData);
            }
         }
      }
   }
}
