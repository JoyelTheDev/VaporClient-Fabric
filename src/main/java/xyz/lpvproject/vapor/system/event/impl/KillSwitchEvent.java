package xyz.lpvproject.vapor.system.event.impl;

import xyz.lpvproject.vapor.system.enums.EventType;
import xyz.lpvproject.vapor.system.event.VaporEvent;

public class KillSwitchEvent extends VaporEvent {
   final Reason reason;

   public KillSwitchEvent(Reason reason) {
      super(EventType.KILL_SWITCH);
      this.reason = reason;
   }

   public boolean isAsync() {
      return false;
   }

   public Reason getReason() {
      return this.reason;
   }

   public static enum Reason {
      UNKNOWN,
      DISCONNECTION,
      SERVER_SWITCH;

      // $FF: synthetic method
      private static Reason[] $values() {
         return new Reason[]{UNKNOWN, DISCONNECTION, SERVER_SWITCH};
      }
   }
}
