package xyz.lpvproject.vapor.system.event.impl;

import xyz.lpvproject.vapor.system.enums.EventType;
import xyz.lpvproject.vapor.system.event.VaporEvent;

public class ContainerCloseEvent extends VaporEvent {
   final int id;
   boolean serverSide;

   public ContainerCloseEvent(int id, boolean serverSide) {
      super(EventType.CONTAINER_CLOSE);
      this.id = id;
      this.serverSide = serverSide;
   }

   public boolean isAsync() {
      return false;
   }

   public int getContainerId() {
      return this.id;
   }

   public boolean isServerSide() {
      return this.serverSide;
   }

   public void setClientSide() {
      this.serverSide = false;
   }
}
