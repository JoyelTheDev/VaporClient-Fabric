package xyz.lpvproject.vapor.screens;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import xyz.lpvproject.vapor.Client;
import xyz.lpvproject.vapor.screens.render.RenderHelper;
import xyz.lpvproject.vapor.screens.widgets.RedButton;
import xyz.lpvproject.vapor.system.enums.CustomFont;
import xyz.lpvproject.vapor.system.font.FontShader;

public class LostConnectionScreen extends Screen {
   final FontShader titleFont;
   final FontShader notifyFont;
   RedButton reconnectButton;
   boolean reconnecting;
   boolean tried;
   boolean reconnected;
   static final int buttonWidth = 150;
   static final int buttonHeight = 20;
   int tries;
   Screen lastScreen;

   public LostConnectionScreen() {
      super(Component.literal("Connection lost"));
      this.titleFont = CustomFont.SF_REGULAR.S30;
      this.notifyFont = CustomFont.ARIAL_MEDIUM.S23;
      this.reconnecting = false;
      this.tried = false;
      this.reconnected = false;
      this.lastScreen = null;
   }

   public void setLastScreen(Screen screen) {
      this.lastScreen = screen;
   }

   public void reset() {
      this.tries = 0;
      this.reconnectButton = null;
      this.reconnecting = this.tried = this.reconnected = false;
   }

   protected void init() {
      Window window = super.minecraft.getWindow();
      int scaledWidth = window.getGuiScaledWidth();
      int scaledHeight = window.getGuiScaledHeight();
      if (this.reconnectButton == null) {
         this.reconnectButton = new RedButton(0, 0, 150, 20, Component.literal("Try reconnect"), CustomFont.SF_REGULAR.S20, (button) -> {
            if (!this.reconnecting) {
               this.reconnecting = true;
               this.tried = true;
               CompletableFuture.supplyAsync(() -> Client.INSTANCE.connect(true)).whenComplete((connected, exc) -> {
                  this.reconnecting = false;
                  this.reconnected = connected;
                  if (connected) {
                     this.reconnectButton.setEnabled(false);
                     CompletableFuture.delayedExecutor(2000L, TimeUnit.MILLISECONDS).execute(() -> RenderSystem.recordRenderCall(() -> this.lostConnectResetScreen()));
                  } else if (++this.tries > 3) {
                     this.reconnectButton.setEnabled(false);
                  }

               });
            }
         }, 120);
      }

      this.reconnectButton.x = (scaledWidth - 150) / 2;
      this.reconnectButton.y = (scaledHeight - 20) / 2;
      this.addRenderableWidget(this.reconnectButton);
      this.addRenderableWidget(new RedButton((scaledWidth - 150) / 2, (scaledHeight - 20) / 2 + 30, 150, 20, Component.literal("Close client"), CustomFont.SF_REGULAR.S20, (button) -> System.exit(0)));
   }

   public void render(PoseStack pPoseStack, int pMouseX, int pMouseY, float pPartialTick) {
      Window window = super.minecraft.getWindow();
      RenderHelper.renderBackground(pPoseStack, window);
      String titleString = this.title.getString();
      this.titleFont.drawString(pPoseStack, titleString, ((float)this.width - this.titleFont.width(titleString)) / 2.0F, window.isFullscreen() ? 5.0F : 10.0F, -1, true);
      String info = "It seems you have lost the connection to our server. Try reconnecting";
      this.notifyFont.drawString(pPoseStack, info, ((float)this.width - this.notifyFont.width(info)) / 2.0F, (float)((window.getGuiScaledHeight() - 20) / 2 - 30), -1, true);
      if (this.tried) {
         String s = this.reconnecting ? "Trying to restore connection..." : (this.reconnected ? "Connection successfully restored" : "Unable to reconnect to the server");
         this.notifyFont.drawString(pPoseStack, s, ((float)this.width - this.notifyFont.width(s)) / 2.0F, (float)((window.getGuiScaledHeight() - 20) / 2 + 70), -1, true);
      }

      super.render(pPoseStack, pMouseX, pMouseY, pPartialTick);
   }

   public void lostConnectResetScreen() {
      synchronized(super.minecraft.screen) {
         super.minecraft.setScreen(this.lastScreen);
      }
   }

   public void onClose() {
   }
}
