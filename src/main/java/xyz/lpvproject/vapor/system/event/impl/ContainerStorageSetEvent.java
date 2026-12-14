package xyz.lpvproject.vapor.system.event.impl;

import java.util.List;
import net.minecraft.world.item.ItemStack;
import xyz.lpvproject.vapor.system.enums.EventType;
import xyz.lpvproject.vapor.system.event.VaporEvent;

public class ContainerStorageSetEvent extends VaporEvent {
   final int windowId;
   final List<ItemStack> items;

   public ContainerStorageSetEvent(int windowId, List<ItemStack> items) {
      super(EventType.CONTAINER_SET);
      this.windowId = windowId;
      this.items = items;
   }

   public boolean isAsync() {
      return false;
   }

   public int getContainerId() {
      return this.windowId;
   }

   public List<ItemStack> getItems() {
      return this.items;
   }
}
