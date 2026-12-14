package de.florianmichael.vialoadingbase.model;

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;

/** @deprecated */
@Deprecated
public class ProtocolRange {
   private final ProtocolVersion lowerBound;
   private final ProtocolVersion upperBound;

   public ProtocolRange(ProtocolVersion lowerBound, ProtocolVersion upperBound) {
      if (lowerBound == null && upperBound == null) {
         throw new RuntimeException("Invalid protocol range");
      } else {
         this.lowerBound = lowerBound;
         this.upperBound = upperBound;
      }
   }

   public static ProtocolRange andNewer(ProtocolVersion version) {
      return new ProtocolRange((ProtocolVersion)null, version);
   }

   public static ProtocolRange singleton(ProtocolVersion version) {
      return new ProtocolRange(version, version);
   }

   public static ProtocolRange andOlder(ProtocolVersion version) {
      return new ProtocolRange(version, (ProtocolVersion)null);
   }

   public boolean contains(ProtocolVersion protocolVersion) {
      if (this.lowerBound != null && protocolVersion.olderThan(this.lowerBound)) {
         return false;
      } else {
         return this.upperBound == null || protocolVersion.olderThanOrEqualTo(this.upperBound);
      }
   }

   public String toString() {
      if (this.lowerBound == null) {
         return this.upperBound.getName() + "+";
      } else if (this.upperBound == null) {
         return this.lowerBound.getName() + "-";
      } else if (this.lowerBound == this.upperBound) {
         return this.lowerBound.getName();
      } else {
         String var10000 = this.lowerBound.getName();
         return var10000 + " - " + this.upperBound.getName();
      }
   }
}
