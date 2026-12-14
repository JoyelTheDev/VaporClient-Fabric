package xyz.lpvproject.vapor.system.forge.modern;

public class ModernChannelData {
   final String name;
   final String marker;

   public ModernChannelData(String name, String marker) {
      this.name = name;
      this.marker = marker;
   }

   public String getName() {
      return this.name;
   }

   public String getMarker() {
      return this.marker;
   }
}
