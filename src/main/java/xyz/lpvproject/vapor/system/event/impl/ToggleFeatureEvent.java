package xyz.lpvproject.vapor.system.event.impl;

import xyz.lpvproject.vapor.features.Feature;
import xyz.lpvproject.vapor.system.enums.EventType;
import xyz.lpvproject.vapor.system.event.VaporEvent;

public class ToggleFeatureEvent extends VaporEvent {
   private final Feature feature;

   public ToggleFeatureEvent(Feature feature) {
      super(EventType.TOGGLE_FEATURE);
      this.feature = feature;
   }

   public boolean isAsync() {
      return false;
   }

   public Feature getToggled() {
      return this.feature;
   }
}
