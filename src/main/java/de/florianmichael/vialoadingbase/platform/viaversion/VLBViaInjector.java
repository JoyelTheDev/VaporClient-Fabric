package de.florianmichael.vialoadingbase.platform.viaversion;

import com.viaversion.viaversion.api.platform.ViaInjector;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import com.viaversion.viaversion.libs.fastutil.objects.ObjectLinkedOpenHashSet;
import com.viaversion.viaversion.libs.gson.JsonObject;
import java.util.SortedSet;

public class VLBViaInjector implements ViaInjector {
   public void inject() {
   }

   public void uninject() {
   }

   public String getDecoderName() {
      return "via-decoder";
   }

   public String getEncoderName() {
      return "via-encoder";
   }

   public SortedSet<ProtocolVersion> getServerProtocolVersions() {
      SortedSet<ProtocolVersion> versions = new ObjectLinkedOpenHashSet();
      versions.addAll(ProtocolVersion.getProtocols());
      return versions;
   }

   public ProtocolVersion getServerProtocolVersion() {
      return (ProtocolVersion)this.getServerProtocolVersions().first();
   }

   public JsonObject getDump() {
      return new JsonObject();
   }
}
