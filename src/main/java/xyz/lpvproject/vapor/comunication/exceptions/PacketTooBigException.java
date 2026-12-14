package xyz.lpvproject.vapor.comunication.exceptions;

public class PacketTooBigException extends Exception {
   final int size;

   public PacketTooBigException(int size) {
      this.size = size;
   }

   public int getSize() {
      return this.size;
   }
}
