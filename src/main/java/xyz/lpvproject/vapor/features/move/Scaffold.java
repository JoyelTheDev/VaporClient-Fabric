package xyz.lpvproject.vapor.features.move;

import xyz.lpvproject.vapor.features.Feature;
import xyz.lpvproject.vapor.system.event.VaporEvent;

public class Scaffold extends Feature {
   protected Scaffold(String name, String description, Feature.Category category, boolean visible) {
      super(name, description, category, visible);
   }

   protected void onEnable() {
   }

   protected void onDisable() {
   }

   public void onEvent(VaporEvent event) {
      switch (event.type) {
         case MOTION_PRE:
         default:
      }
   }
}
