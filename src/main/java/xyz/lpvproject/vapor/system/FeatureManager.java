package xyz.lpvproject.vapor.system;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.jetbrains.annotations.Nullable;
import xyz.lpvproject.vapor.Client;
import xyz.lpvproject.vapor.features.Feature;
import xyz.lpvproject.vapor.system.enums.PlanType;
import xyz.lpvproject.vapor.system.font.FontShader;

public class FeatureManager {
   public static final List<Character> alphabet = Lists.newArrayList(Arrays.asList('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q', 'r', 's', 't', 'u', 'v', 'w', 'x', 'y', 'z'));
   protected final Map<Class<? extends Feature>, Feature> modules = Maps.newHashMap();

   public FeatureManager() {
      PlanType planType = Client.INSTANCE.getPlanType();
      int planLevel = planType.ordinal();

      for(int i = 0; i <= planLevel; ++i) {
         Arrays.stream(PlanType.values()[i].getPlanFeatures()).forEach((feature) -> this.modules.put(feature.getClass(), feature));
      }

   }

   public Collection<Feature> getAllFeatures(boolean length, FontShader font) {
      Collection<Feature> modules = this.modules.values();
      if (length) {
         modules = (Collection)modules.stream().sorted(new LengthComparator(font)).collect(Collectors.toList());
      }

      return modules;
   }

   public <T extends Feature> T getFeature(Class<T> feature) {
      return (T)(this.modules.get(feature));
   }

   @Nullable
   public Feature getModuleByName(String name, boolean caseSensitive) {
      return this.modules.values().stream().filter((feature) -> {
         String fName = feature.getName();
         return caseSensitive ? fName.equals(name) : fName.equalsIgnoreCase(name);
      }).findAny().orElse(null);
   }

   public Collection<Feature> getModulesByCategory(Feature.Category category) {
      return (Collection)this.modules.values().stream().filter((feature) -> feature.getCategory().equals(category)).collect(Collectors.toList());
   }

   public Collection<Feature> getModulesByKeybind(int key) {
      return (Collection)this.modules.values().stream().filter((feature) -> feature.getBinding() == key).collect(Collectors.toList());
   }

   static class LetterComparator implements Comparator<Feature> {
      public int compare(Feature first, Feature second) {
         int delta = FeatureManager.alphabet.indexOf(first.getName().charAt(0)) - FeatureManager.alphabet.indexOf(second.getName().charAt(0));
         return delta == 0 ? delta : (delta < 0 ? 1 : -1);
      }
   }

   static class LengthComparator implements Comparator<Feature> {
      final FontShader font;

      public LengthComparator(FontShader font) {
         this.font = font;
      }

      public int compare(Feature first, Feature second) {
         float delta = this.font.width(first.getName()) - this.font.width(second.getName());
         return delta == 0.0F ? 0 : (delta < 0.0F ? 1 : -1);
      }
   }
}
