package xyz.lpvproject.vapor.features;

import com.google.common.collect.Lists;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import xyz.lpvproject.vapor.Client;
import xyz.lpvproject.vapor.features.settings.Setting;
import xyz.lpvproject.vapor.system.EventManager;
import xyz.lpvproject.vapor.system.LogManager;
import xyz.lpvproject.vapor.system.enums.EventType;
import xyz.lpvproject.vapor.system.enums.StaticResource;
import xyz.lpvproject.vapor.system.event.VaporEvent;
import xyz.lpvproject.vapor.system.event.impl.ToggleFeatureEvent;

public abstract class Feature {
   final String name;
   final String description;
   final Category category;
   final boolean visible;
   protected final List<Setting<?>> settings = Lists.newArrayList();
   boolean enabled;
   int bind = -999;

   protected Feature(String name, String description, Category category, boolean visible) {
      this.name = name;
      this.description = description;
      this.category = category;
      this.visible = visible;
   }

   protected abstract void onEnable();

   protected abstract void onDisable();

   public void onEvent(VaporEvent event) {
      if (event.type == EventType.KILL_SWITCH && this instanceof ICrasher) {
         this.alert(this.name + " has been disabled! (kill-switch)");
         this.toggle();
      }

   }

   protected void setEventFutureTask(EventType type, Function<VaporEvent, Boolean> task) {
      this.client().getEventManager().addEventTask(type, task);
   }

   protected void debug(Object... params) {
      LogManager.printChat(String.format(" %s".repeat(params.length), params), false);
   }

   protected void alert(String message) {
      LogManager.printChat(message, true);
   }

   protected Minecraft mc() {
      return Minecraft.getInstance();
   }

   protected Client client() {
      return Client.INSTANCE;
   }

   protected ProtocolVersion protocol() {
      return this.client().getProtocolManager().getCurrentProtocol();
   }

   public void toggle() {
      Minecraft minecraft = this.mc();
      LocalPlayer player = minecraft.player;
      if (player != null) {
         minecraft.level.playLocalSound(minecraft.player.blockPosition(), SoundEvents.EGG_THROW, SoundSource.AMBIENT, 1.0F, this.enabled ? 1.0F : 2.0F, false);
      }

      if (this.enabled) {
         this.onDisable();
      } else {
         this.onEnable();
      }

      this.enabled = !this.enabled;
      EventManager em = this.client().getEventManager();
      if (em != null) {
         em.checkAndDispatch(new ToggleFeatureEvent(this));
      }

   }

   public void setEnabled(boolean state) {
      this.enabled = state;
   }

   public Category getCategory() {
      return this.category;
   }

   public String getName() {
      return this.name;
   }

   public String getDescription() {
      return this.description;
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public boolean isVisible() {
      return this.visible;
   }

   public void bind(int key) {
      this.bind = key;
   }

   public int getBinding() {
      return this.bind;
   }

   public List<Setting<?>> getSettings() {
      return this.settings;
   }

   public boolean hasSettings() {
      return this.settings.size() > 0;
   }

   protected class UsableItemStack {
      public static final ItemStack GENERIC;

      static {
         GENERIC = new ItemStack(Items.STONE);
      }
   }

   public static enum Category {
      EXPLOIT(StaticResource.EXPLOIT_LOGO),
      COMBAT(StaticResource.COMBAT_LOGO),
      MOVEMENT(StaticResource.MOVEMENT_LOGO),
      RENDER(StaticResource.RENDER_LOGO),
      UNDEFINED((StaticResource)null);

      final StaticResource logo;

      private Category(StaticResource logo) {
         this.logo = logo;
      }

      public ResourceLocation getLogo() {
         return this.logo.getResource();
      }

      // $FF: synthetic method
      private static Category[] $values() {
         return new Category[]{EXPLOIT, COMBAT, MOVEMENT, RENDER, UNDEFINED};
      }
   }
}
