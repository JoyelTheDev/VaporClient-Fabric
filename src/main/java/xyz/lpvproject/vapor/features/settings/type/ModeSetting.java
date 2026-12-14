package xyz.lpvproject.vapor.features.settings.type;

import com.mojang.datafixers.util.Pair;
import org.jetbrains.annotations.Nullable;
import xyz.lpvproject.vapor.features.settings.Setting;

public class ModeSetting extends Setting<String> {
   final String[] values;
   int index;

   public ModeSetting(String name, String[] values, @Nullable Pair<BooleanSetting, Boolean> parent) {
      super(name, parent);
      this.values = values;
   }

   public ModeSetting(String name, String[] values, @Nullable ModeSetting parent, boolean allValues, String... parentValues) {
      super(name, parent, allValues, parentValues);
      this.values = values;
   }

   public ModeSetting(String name, String[] values, BooleanSetting[] parents, boolean[] states) {
      super(name, parents, states);
      this.values = values;
   }

   public ModeSetting(String name, String[] values, @Nullable ModeSetting[] parent, String[][] parentValues) {
      super(name, parent, parentValues);
      this.values = values;
   }

   public String[] getValues() {
      return this.values;
   }

   public String get() {
      return this.values[this.index];
   }

   public Setting.Type getType() {
      return Setting.Type.MODE;
   }

   public void increment() {
      this.index = this.index++ > this.values.length - 2 ? 0 : this.index;
   }
}
