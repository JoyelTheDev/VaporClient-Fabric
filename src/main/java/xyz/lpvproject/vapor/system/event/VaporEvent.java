package xyz.lpvproject.vapor.system.event;

import xyz.lpvproject.vapor.system.enums.EventType;

public abstract class VaporEvent {
   public final EventType type;
   boolean cancelled;

   public VaporEvent(EventType type) {
      this.type = type;
   }

   public abstract boolean isAsync();

   public boolean isCancelled() {
      return this.cancelled;
   }

   public void setCancelled(boolean cancelled) {
      this.cancelled = cancelled;
   }
}
