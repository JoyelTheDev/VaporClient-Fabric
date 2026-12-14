package xyz.lpvproject.vapor.comunication.exceptions;

public class TruncatedPacketException extends Exception {
   final int expectedSize;
   final int size;

   public TruncatedPacketException(int expectedSize, int size) {
      this.expectedSize = expectedSize;
      this.size = size;
   }

   public int getExpectedSize() {
      return this.expectedSize;
   }

   public int getSize() {
      return this.size;
   }
}
