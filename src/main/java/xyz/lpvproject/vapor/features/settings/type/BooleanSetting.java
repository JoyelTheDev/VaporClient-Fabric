package xyz.lpvproject.vapor.features.settings.type;

import com.mojang.datafixers.util.Pair;
import org.jetbrains.annotations.Nullable;
import xyz.lpvproject.vapor.features.settings.Setting;

public class BooleanSetting extends Setting<Boolean> {
   boolean value;

   public BooleanSetting(String name, boolean value, Pair<BooleanSetting, Boolean> parent) {
      super(name, parent);
      this.value = value;
   }

   public BooleanSetting(String name, boolean value, @Nullable ModeSetting parent, boolean allValues, String... values) {
      super(name, parent, allValues, values);
      this.value = value;
   }

   public BooleanSetting(String name, boolean value, BooleanSetting[] parents, boolean[] states) {
      super(name, parents, states);
      this.value = value;
   }

   public BooleanSetting(String name, boolean value, @Nullable ModeSetting[] parents, String[][] values) {
      super(name, parents, values);
      this.value = value;
   }

   public void toggle() {
      this.value = !this.value;
   }

   public Boolean get() {
      return this.value;
   }

   public Setting.Type getType() {
      return Setting.Type.BOOLEAN;
   }
}
