package xyz.lpvproject.vapor.system.event.impl;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.world.inventory.MenuType;
import xyz.lpvproject.vapor.system.enums.EventType;
import xyz.lpvproject.vapor.system.event.VaporEvent;

public class OpenContainerEvent extends VaporEvent {
   final String title;
   final MenuType<?> type;
   final int id;
   boolean silent;
   final Map<Class<?>, String> manualChecks = Maps.newLinkedHashMap();

   public OpenContainerEvent(String title, MenuType<?> type, int id) {
      super(EventType.CONTAINER_OPEN);
      this.title = title;
      this.type = type;
      this.id = id;
   }

   public boolean isAsync() {
      return false;
   }

   public String getContainerTitle() {
      return this.title;
   }

   public MenuType<?> getContainerType() {
      return this.type;
   }

   public int getContainerId() {
      return this.id;
   }

   public boolean isSilent() {
      return this.silent;
   }

   public void setSilent() {
      this.silent = true;
   }

   public boolean shouldCheckManually() {
      return !this.manualChecks.isEmpty();
   }

   public void addManualListener(Object from, String message) {
      this.manualChecks.put(from.getClass(), message);
   }

   public Map<Class<?>, String> getManualListeners() {
      return this.manualChecks;
   }
}
