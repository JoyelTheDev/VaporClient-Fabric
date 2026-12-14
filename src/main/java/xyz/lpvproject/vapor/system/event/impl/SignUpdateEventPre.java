package xyz.lpvproject.vapor.system.event.impl;

import net.minecraft.core.BlockPos;
import xyz.lpvproject.vapor.system.enums.EventType;
import xyz.lpvproject.vapor.system.event.VaporEvent;

public class SignUpdateEventPre extends VaporEvent {
   final BlockPos position;

   public SignUpdateEventPre(BlockPos position) {
      super(EventType.SIGN_PRE_UPDATE);
      this.position = position;
   }

   public boolean isAsync() {
      return false;
   }

   public BlockPos getPosition() {
      return this.position;
   }
}
