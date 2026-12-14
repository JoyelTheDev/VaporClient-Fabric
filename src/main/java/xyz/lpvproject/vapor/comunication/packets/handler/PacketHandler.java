package xyz.lpvproject.vapor.comunication.packets.handler;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import xyz.lpvproject.vapor.comunication.packets.ClientboundPacket;
import xyz.lpvproject.vapor.comunication.packets.PacketBuf;
import xyz.lpvproject.vapor.comunication.packets.PacketType;
import xyz.lpvproject.vapor.comunication.packets.VpsboundPacket;

public class PacketHandler {
   final SecretKeySpec encryptionKey;
   final DataOutputStream output;

   public PacketHandler(byte[] key, DataOutputStream output) {
      this.encryptionKey = new SecretKeySpec(key, "AES");
      this.output = output;
   }

   public ClientboundPacket readPacket(DataInputStream input) throws Exception {
      int packetId = input.readShort();
      ClientboundPacket packet = PacketType.CLIENTBOUND.packetFromId(packetId);
      int packetSize = input.readInt();
      byte[] data = new byte[packetSize];
      input.read(data);
      Cipher decrypt = Cipher.getInstance("AES");
      decrypt.init(2, this.encryptionKey);
      byte[] decryptedData = decrypt.doFinal(data);
      PacketBuf buf = new PacketBuf(decryptedData);
      packet.read(buf);
      buf.release();
      return packet;
   }

   public boolean writePacket(VpsboundPacket packet) {
      try {
         this.output.writeShort(PacketType.VPSBOUND.getPacketId(packet.getClass()));
         ByteArrayOutputStream packetBytes = new ByteArrayOutputStream();

         byte[] data;
         try {
            DataOutputStream dataStream = new DataOutputStream(packetBytes);

            try {
               packet.write(dataStream);
               Cipher encrypt = Cipher.getInstance("AES");
               encrypt.init(1, this.encryptionKey);
               data = encrypt.doFinal(packetBytes.toByteArray());
            } catch (Throwable var9) {
               try {
                  dataStream.close();
               } catch (Throwable var8) {
                  var9.addSuppressed(var8);
               }

               throw var9;
            }

            dataStream.close();
         } catch (Throwable var10) {
            try {
               packetBytes.close();
            } catch (Throwable var7) {
               var10.addSuppressed(var7);
            }

            throw var10;
         }

         packetBytes.close();
         this.output.writeInt(data.length);
         this.output.write(data);
         this.output.flush();
         return true;
      } catch (Exception exception) {
         exception.printStackTrace();
         return false;
      }
   }
}
