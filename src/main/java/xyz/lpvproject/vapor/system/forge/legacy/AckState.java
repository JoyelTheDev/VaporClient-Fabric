package xyz.lpvproject.vapor.system.forge.legacy;

public enum AckState {
   WAITINGSERVERDATA,
   WAITINGSERVERCOMPLETE,
   PENDINGCOMPLETE;

   // $FF: synthetic method
   private static AckState[] $values() {
      return new AckState[]{WAITINGSERVERDATA, WAITINGSERVERCOMPLETE, PENDINGCOMPLETE};
   }
}
