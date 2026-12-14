package xyz.lpvproject.vapor.system.event.impl;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import xyz.lpvproject.vapor.system.enums.EventType;
import xyz.lpvproject.vapor.system.event.VaporEvent;

public class SignUpdateEventPost extends VaporEvent {
   final BlockPos position;
   final Component[] lines;

   public SignUpdateEventPost(BlockPos position, Component[] lines) {
      super(EventType.SIGN_POST_UPDATE);
      this.position = position;
      this.lines = lines;
   }

   public boolean isAsync() {
      return false;
   }

   public BlockPos getPosition() {
      return this.position;
   }

   public Component[] getLines() {
      return this.lines;
   }
}
