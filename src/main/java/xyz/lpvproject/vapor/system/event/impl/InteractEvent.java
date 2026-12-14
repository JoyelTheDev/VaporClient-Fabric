package xyz.lpvproject.vapor.system.event.impl;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import xyz.lpvproject.vapor.system.enums.EventType;
import xyz.lpvproject.vapor.system.event.VaporEvent;

public class InteractEvent extends VaporEvent {
   final BlockHitResult hit;
   final InteractionHand hand;

   public InteractEvent(BlockHitResult hit, InteractionHand hand) {
      super(EventType.INTERACT);
      this.hit = hit;
      this.hand = hand;
   }

   public boolean isAsync() {
      return false;
   }

   public BlockHitResult getHit() {
      return this.hit;
   }

   public InteractionHand getHand() {
      return this.hand;
   }
}
