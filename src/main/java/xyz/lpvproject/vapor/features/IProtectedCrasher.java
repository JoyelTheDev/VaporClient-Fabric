package xyz.lpvproject.vapor.features;

public abstract class IProtectedCrasher extends ICrasher {
   protected String[] data;

   public IProtectedCrasher(String name, String description, Feature.Category category) {
      super(name, description, category);
   }

   public void _toggle() {
      super._toggle();
      if (!this.enabled) {
         this.data = null;
      }

   }

   protected abstract boolean verifyPreToggle();

   public void toggleWithData(String[] data) {
      this.data = data;
      this._toggle();
   }
}
