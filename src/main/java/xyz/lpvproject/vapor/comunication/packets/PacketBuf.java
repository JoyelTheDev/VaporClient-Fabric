package xyz.lpvproject.vapor.comunication.packets;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import xyz.lpvproject.vapor.comunication.user.VaporUser;
import xyz.lpvproject.vapor.system.enums.PlanType;

public class PacketBuf {
   final DataInputStream data;
   boolean released;

   public PacketBuf(byte[] data) {
      this.data = new DataInputStream(new ByteArrayInputStream(data));
   }

   public byte readByte() throws Exception {
      return this.data.readByte();
   }

   public long readLong() throws Exception {
      return this.data.readLong();
   }

   public String readUTF() throws Exception {
      return this.data.readUTF();
   }

   public boolean readBoolean() throws Exception {
      return this.data.readBoolean();
   }

   public VaporUser readUser() throws Exception {
      return new VaporUser((PlanType)this.readEnum(PlanType.class), this.readUTF());
   }

   public <T extends Enum<T>> T readEnum(Class<T> clazz) throws Exception {
      return (T)((Enum[])clazz.getEnumConstants())[this.data.readByte()];
   }

   public void release() throws Exception {
      if (this.released) {
         throw new RuntimeException("Buf already released!");
      } else {
         this.data.close();
      }
   }
}
