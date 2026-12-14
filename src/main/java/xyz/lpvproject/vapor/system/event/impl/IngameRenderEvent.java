package xyz.lpvproject.vapor.system.event.impl;

import com.mojang.blaze3d.vertex.PoseStack;
import xyz.lpvproject.vapor.system.enums.EventType;
import xyz.lpvproject.vapor.system.event.VaporEvent;

public class IngameRenderEvent extends VaporEvent {
   final PoseStack pStack;

   public IngameRenderEvent(PoseStack pStack) {
      super(EventType.INGAME_RENDER);
      this.pStack = pStack;
   }

   public boolean isAsync() {
      return false;
   }

   public PoseStack getStack() {
      return this.pStack;
   }
}
