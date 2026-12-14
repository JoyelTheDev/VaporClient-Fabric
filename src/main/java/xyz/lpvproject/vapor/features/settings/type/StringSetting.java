package xyz.lpvproject.vapor.features.settings.type;

import com.mojang.datafixers.util.Pair;
import java.util.function.Function;
import org.jetbrains.annotations.Nullable;
import xyz.lpvproject.vapor.features.settings.Setting;

public class StringSetting extends Setting<String> {
   String value = "";
   final Function<Character, Boolean> filter;

   public StringSetting(String name, @Nullable Function<Character, Boolean> filter, @Nullable ModeSetting parent, boolean allValues, String... values) {
      super(name, parent, allValues, values);
      this.filter = filter;
   }

   public StringSetting(String name, @Nullable Function<Character, Boolean> filter, @Nullable BooleanSetting[] parents, boolean[] states) {
      super(name, parents, states);
      this.filter = filter;
   }

   public StringSetting(String name, @Nullable Function<Character, Boolean> filter, @Nullable Pair<BooleanSetting, Boolean> parent) {
      super(name, parent);
      this.filter = filter;
   }

   public String get() {
      return this.value;
   }

   public StringSetting buildSet(String value) {
      this.value = value;
      return this;
   }

   public void set(String value) {
      this.value = value;
   }

   public Function<Character, Boolean> getFilter() {
      return this.filter;
   }

   public Setting.Type getType() {
      return Setting.Type.STRING;
   }
}
