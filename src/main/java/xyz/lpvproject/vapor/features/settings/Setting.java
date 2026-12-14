package xyz.lpvproject.vapor.features.settings;

import com.mojang.datafixers.util.Pair;
import java.util.Arrays;
import java.util.List;
import org.jetbrains.annotations.Nullable;
import xyz.lpvproject.vapor.features.settings.type.BooleanSetting;
import xyz.lpvproject.vapor.features.settings.type.ModeSetting;

public abstract class Setting<T> {
   final String name;
   final Setting<?>[] parents;
   boolean[] parentStates;
   String[][] parentValues;

   public Setting(String name, @Nullable Pair<BooleanSetting, Boolean> parent) {
      this(name, parent == null ? null : new BooleanSetting[]{(BooleanSetting)parent.getFirst()}, parent == null ? null : new boolean[]{(Boolean)parent.getSecond()});
   }

   public Setting(String name, @Nullable ModeSetting parent, boolean allValues, String... values) {
      this(name, new ModeSetting[]{parent}, new String[][]{allValues ? parent.getValues() : values});
   }

   public Setting(String name, BooleanSetting[] parents, boolean[] states) {
      this.name = name;
      this.parents = parents;
      this.parentStates = states;
   }

   public Setting(String name, BooleanSetting[] parents, BooleanSetting[] alternatives, boolean[] states) {
      this.name = name;
      this.parents = parents;
      this.parentStates = states;
   }

   public Setting(String name, @Nullable ModeSetting[] parents, String[][] values) {
      this.name = name;
      this.parents = parents;
      this.parentValues = values;
   }

   public String getName() {
      return this.name;
   }

   public Setting<?>[] getParentSettings() {
      return this.parents;
   }

   public boolean hasParent() {
      return this.parents != null;
   }

   public boolean[] getBooleanParentStates() {
      return this.parentStates;
   }

   public String[][] getModeParentValues() {
      return this.parentValues;
   }

   public boolean isVisible() {
      if (this.hasParent()) {
         for(int i = 0; i < this.parents.length; ++i) {
            Setting<?> parent = this.parents[i];
            if (!parent.isVisible()) {
               return false;
            }

            switch (parent.getType()) {
               case BOOLEAN:
                  if (((BooleanSetting)parent).get() != this.parentStates[i]) {
                     return false;
                  }
                  break;
               case MODE:
                  List<String> values = Arrays.asList(this.parentValues[i]);
                  if (!values.contains(((ModeSetting)parent).get())) {
                     return false;
                  }
            }
         }
      }

      return true;
   }

   public abstract T get();

   public abstract Type getType();

   public static enum Type {
      MODE,
      SLIDER,
      BOOLEAN,
      STRING;

      // $FF: synthetic method
      private static Type[] $values() {
         return new Type[]{MODE, SLIDER, BOOLEAN, STRING};
      }
   }
}
