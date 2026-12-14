package xyz.lpvproject.vapor.features.render;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.datafixers.util.Pair;
import java.awt.Color;
import java.text.DecimalFormat;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.phys.Vec3;
import xyz.lpvproject.vapor.Client;
import xyz.lpvproject.vapor.comunication.NettyClient;
import xyz.lpvproject.vapor.features.Feature;
import xyz.lpvproject.vapor.features.helper.exploit.LagDetectionHelper;
import xyz.lpvproject.vapor.features.settings.type.BooleanSetting;
import xyz.lpvproject.vapor.screens.animation.Animate;
import xyz.lpvproject.vapor.screens.animation.Easing;
import xyz.lpvproject.vapor.system.enums.CustomFont;
import xyz.lpvproject.vapor.system.event.VaporEvent;
import xyz.lpvproject.vapor.system.event.impl.IngameRenderEvent;
import xyz.lpvproject.vapor.system.event.impl.ToggleFeatureEvent;
import xyz.lpvproject.vapor.system.font.FontShader;

public class FHud extends Feature {
   Collection<Feature> modules;
   public final BooleanSetting logo = new BooleanSetting("Logo", true, (Pair)null);
   public final BooleanSetting arrayList = new BooleanSetting("Feature list", true, (Pair)null);
   final Map<String, Function<LocalPlayer, String>> infoMap = new LinkedHashMap<>();
   final Map<Feature, Animate> updatedFeatures = new ConcurrentHashMap<>();
   final Function<Float, Animate> animationGenerator = (length) -> (new Animate()).setMin(0.0F).setMax(10.0F + length);
   final DecimalFormat posFormat = new DecimalFormat("#.#");
   long lastPacketTime;

   public FHud() {
      super("Hud", "Client ingame display view", Feature.Category.RENDER, false);
      this.toggle();
      Minecraft mc = this.mc();
      this.infoMap.put("Ip", (player) -> {
         ServerData data = mc.getCurrentServer();
         if (data == null) {
            throw new RuntimeException();
         } else {
            return data.ip;
         }
      });
      this.infoMap.put("Brand", (player) -> {
         String brand;
         if (!mc.isLocalServer() && mc.getConnection() != null && (brand = player.getServerBrand()) != null) {
            return brand;
         } else {
            throw new RuntimeException();
         }
      });
      this.infoMap.put("XYZ", (player) -> {
         Vec3 position = player.position();
         String var10000 = this.posFormat.format(position.x).replace(",", ".");
         return var10000 + ", " + this.posFormat.format(position.y).replace(",", ".") + ", " + this.posFormat.format(position.z).replace(",", ".");
      });
      this.infoMap.put("LAG", (player) -> {
         if (mc.isLocalServer()) {
            throw new RuntimeException();
         } else if (LagDetectionHelper.getHandle().isServerLagging(1000L)) {
            if (this.lastPacketTime == -1L) {
               this.lastPacketTime = System.currentTimeMillis();
            }

            return String.valueOf(System.currentTimeMillis() - this.lastPacketTime);
         } else {
            this.lastPacketTime = -1L;
            throw new RuntimeException();
         }
      });
   }

   protected void onEnable() {
   }

   protected void onDisable() {
   }

   public void onEvent(VaporEvent event) {
      switch (event.type) {
         case INGAME_RENDER:
            this.render(((IngameRenderEvent)event).getStack());
            break;
         case TOGGLE_FEATURE:
            if (this.arrayList.get()) {
               ToggleFeatureEvent tfe = (ToggleFeatureEvent)event;
               Feature toggled = tfe.getToggled();
               if (toggled.isEnabled()) {
                  this.updatedFeatures.put(toggled, this.animationGenerator.apply(CustomFont.ARIAL_MEDIUM.S20.width(toggled.getName())));
               } else {
                  this.updatedFeatures.remove(toggled);
               }
            }
      }

   }

   void render(PoseStack stack) {
      Minecraft mc = this.mc();
      Client client = this.client();
      Window window = this.mc().getWindow();
      LocalPlayer player = mc.player;
      FontShader arialMedium20 = CustomFont.ARIAL_MEDIUM.S20;
      if (this.modules == null) {
         this.modules = this.client().getFeatureManager().getAllFeatures(true, arialMedium20);
      }

      RenderSystem.setShader(GameRenderer::getPositionColorTexShader);
      RenderSystem.enableBlend();
      int infoOffset = 5;
      if (this.logo.get()) {
         CustomFont.SEGOE_UI_SEMIBOLD.S40.drawString(stack, "Vapor", 3.0F, 3.0F, new Color(78, 41, 41), new Color(225, 77, 70), 2, true);
         CustomFont.SF_REGULAR.S15.drawString(stack, client.getPlanType().name().toUpperCase(), 63.0F, 18.0F, Color.RED, new Color(255, 60, 234), 5, true);
         infoOffset = 35;
      }

      FontShader SF_19 = CustomFont.SF_REGULAR.S19;
      NettyClient netty = client.getNettyClient();
      String pingInfo = netty == null ? "dsc.gg/attacksqd2" : "Ping: " + netty.getConnectionPing();
      SF_19.drawString(stack, pingInfo, 3.0F, (float)infoOffset, (new Color(225, 77, 70)).getRGB(), true);
      infoOffset += 20;

      for(String info : this.infoMap.keySet()) {
         float infoWidth = SF_19.width(info);

         try {
            String infoData = this.infoMap.get(info).apply(player);
            SF_19.drawString(stack, info + ":", 3.0F, (float)infoOffset, -6184543, true);
            SF_19.drawString(stack, infoData, infoWidth + 9.0F, (float)infoOffset, -9211021, true);
            infoOffset += 13;
         } catch (RuntimeException var17) {
         }
      }

      if (this.arrayList.get()) {
         int offset = 10;

         for(Feature feature : this.modules) {
            if (feature.isVisible() && feature.isEnabled()) {
               String name = feature.getName();
               float distanceX;
               if (this.updatedFeatures.containsKey(feature)) {
                  Animate animation = this.updatedFeatures.get(feature);
                  animation.setSpeed(100.0F);
                  animation.setEase(Easing.CUBIC_OUT);
                  distanceX = animation.getValue();
                  animation.update();
                  if (animation.getValue() >= animation.getMax()) {
                     this.updatedFeatures.remove(feature);
                  }
               } else {
                  distanceX = 10.0F + arialMedium20.width(name);
               }

               arialMedium20.drawString(stack, name, (float)window.getGuiScaledWidth() - distanceX, (float)offset, new Color(78, 41, 41), new Color(225, 77, 70), 60, true);
               offset += 12;
            }
         }
      }

      RenderSystem.disableBlend();
   }
}
