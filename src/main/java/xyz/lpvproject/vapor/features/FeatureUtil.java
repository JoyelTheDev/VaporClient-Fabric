package xyz.lpvproject.vapor.features;

public abstract class FeatureUtil extends Feature {
   public FeatureUtil(String name, String description) {
      super(name, description, Feature.Category.UNDEFINED, false);
      this.toggle();
   }

   public void onEnable() {
   }

   public void onDisable() {
   }
}
