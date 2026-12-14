package xyz.lpvproject.vapor.comunication.packets;

import xyz.lpvproject.vapor.comunication.packets.clientbound.CBCrashPermissionResponsePacket;
import xyz.lpvproject.vapor.comunication.packets.clientbound.CBIrcMessagePacket;
import xyz.lpvproject.vapor.comunication.packets.clientbound.CBKeepAlivePacket;
import xyz.lpvproject.vapor.comunication.packets.clientbound.CBSetUserPlanPacket;
import xyz.lpvproject.vapor.comunication.packets.clientbound.CBVpsMessagePacket;
import xyz.lpvproject.vapor.comunication.packets.vpsbound.SBCloseClientPacket;
import xyz.lpvproject.vapor.comunication.packets.vpsbound.SBKeepAlivePacket;
import xyz.lpvproject.vapor.comunication.packets.vpsbound.SBLogCrasherPacket;
import xyz.lpvproject.vapor.comunication.packets.vpsbound.SBSendIRCPacket;
import xyz.lpvproject.vapor.comunication.packets.vpsbound.SBUnlockCrasherPacket;

public class PacketType<T extends Packet> {
   public static final PacketType<ClientboundPacket> CLIENTBOUND = new PacketType<ClientboundPacket>(new Class[]{CBKeepAlivePacket.class, CBSetUserPlanPacket.class, CBVpsMessagePacket.class, CBIrcMessagePacket.class, CBCrashPermissionResponsePacket.class});
   public static final PacketType<VpsboundPacket> VPSBOUND = new PacketType<VpsboundPacket>(new Class[]{SBKeepAlivePacket.class, SBCloseClientPacket.class, SBSendIRCPacket.class, SBUnlockCrasherPacket.class, SBLogCrasherPacket.class});
   final Class<? extends Packet>[] packets;

   public PacketType(Class<? extends T>... packets) {
      this.packets = packets;
   }

   public int getPacketId(Class<? extends Packet> packetClass) {
      for(int i = 0; i < this.packets.length; ++i) {
         if (this.packets[i] == packetClass) {
            return i;
         }
      }

      return -1;
   }

   public T packetFromId(int id) {
      try {
         return (T)(this.packets[id].getDeclaredConstructor().newInstance());
      } catch (Exception var3) {
         return null;
      }
   }
}
