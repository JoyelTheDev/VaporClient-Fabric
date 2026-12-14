package xyz.lpvproject.vapor.features.settings.type;

import com.mojang.datafixers.util.Pair;
import org.jetbrains.annotations.Nullable;
import xyz.lpvproject.vapor.features.settings.Setting;

public class SliderSetting extends Setting<Number> {
   final Number minValue;
   final Number maxValue;
   final Number increment;
   Number value;

   public SliderSetting(String name, Number value, Number minValue, Number maxValue, Number increment, @Nullable Pair<BooleanSetting, Boolean> parent) {
      super(name, parent);
      this.value = value;
      this.minValue = minValue;
      this.maxValue = maxValue;
      this.increment = increment;
   }

   public SliderSetting(String name, Number value, Number minValue, Number maxValue, Number increment, @Nullable ModeSetting parent, boolean allValues, String... values) {
      super(name, parent, allValues, values);
      this.value = value;
      this.minValue = minValue;
      this.maxValue = maxValue;
      this.increment = increment;
   }

   public SliderSetting(String name, Number value, Number minValue, Number maxValue, Number increment, BooleanSetting[] parents, boolean[] states) {
      super(name, parents, states);
      this.value = value;
      this.minValue = minValue;
      this.maxValue = maxValue;
      this.increment = increment;
   }

   public SliderSetting(String name, Number value, Number minValue, Number maxValue, Number increment, @Nullable ModeSetting[] parent, String[][] values) {
      super(name, parent, values);
      this.value = value;
      this.minValue = minValue;
      this.maxValue = maxValue;
      this.increment = increment;
   }

   public Number get() {
      return this.value;
   }

   public Setting.Type getType() {
      return Setting.Type.SLIDER;
   }

   public Number getMin() {
      return this.minValue;
   }

   public Number getMax() {
      return this.maxValue;
   }

   public Number getIncrement() {
      return this.increment;
   }

   public void setValue(Number value) {
      if (this.increment instanceof Integer) {
         this.value = value.intValue();
      } else if (this.increment instanceof Double) {
         this.value = value.doubleValue();
      } else if (this.increment instanceof Float) {
         this.value = value.floatValue();
      } else if (this.increment instanceof Long) {
         this.value = value.longValue();
      }

   }
}
