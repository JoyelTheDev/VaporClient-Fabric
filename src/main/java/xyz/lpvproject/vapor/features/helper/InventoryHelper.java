package xyz.lpvproject.vapor.features.helper;

import java.util.List;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public class InventoryHelper {
   public static int findFirstOccupiedSlot(Inventory inventory, boolean armor) {
      int slot = -1;
      List<ItemStack> inner = inventory.items;
      boolean onlyArmor = false;

      for(int i = 0; i < inner.size(); ++i) {
         if (!((ItemStack)inner.get(i)).isEmpty()) {
            slot = i;
            break;
         }
      }

      if (slot == -1 && armor) {
         List<ItemStack> upper = inventory.armor;

         for(int i = 0; i < upper.size(); ++i) {
            if (!((ItemStack)upper.get(i)).isEmpty()) {
               onlyArmor = true;
               slot = i;
               break;
            }
         }
      }

      if (slot >= 0 && slot <= 8) {
         if (onlyArmor) {
            slot = Math.abs(slot - 8);
         } else {
            slot += 36;
         }
      }

      return slot;
   }

   public static int findFirstOccupiedSlot(List<ItemStack> inventory) {
      for(int i = 0; i < inventory.size(); ++i) {
         if (!((ItemStack)inventory.get(i)).isEmpty()) {
            return i;
         }
      }

      return -1;
   }

   public static int findFirstEmptySlot(List<ItemStack> inventory) {
      for(int i = 0; i < inventory.size(); ++i) {
         if (((ItemStack)inventory.get(i)).isEmpty()) {
            return i;
         }
      }

      return -1;
   }
}
