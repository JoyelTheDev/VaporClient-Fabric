package xyz.lpvproject.vapor.screens;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.client.gui.screens.Overlay;
import net.minecraft.server.packs.resources.ReloadInstance;
import xyz.lpvproject.vapor.Client;
import xyz.lpvproject.vapor.screens.render.RenderHelper;
import xyz.lpvproject.vapor.system.enums.CustomShader;

public class LoadingScreen extends LoadingOverlay {
   final RenderHelper.ShaderBuilder shaderBuilder = RenderHelper.ShaderBuilder.init();
   Client client;

   public LoadingScreen(Minecraft pMinecraft, ReloadInstance pReload, Consumer<Optional<Throwable>> pOnFinish, boolean pFadeIn) {
      super(pMinecraft, pReload, pOnFinish, pFadeIn);
   }

   public void render(PoseStack pPoseStack, int pMouseX, int pMouseY, float pPartialTick) {
      Window window = super.minecraft.getWindow();
      int width = window.getGuiScaledWidth();
      int height = window.getGuiScaledHeight();
      this.shaderBuilder.draw(CustomShader.LOADING_SCREEN, pPoseStack.last().pose(), window);
      if (super.reload.isDone()) {
         try {
            super.reload.checkExceptions();
            super.onFinish.accept(Optional.empty());
         } catch (Throwable throwable) {
            super.onFinish.accept(Optional.of(throwable));
         }

         if (super.minecraft.screen != null) {
            super.minecraft.setOverlay((Overlay)null);
            super.minecraft.screen.init(super.minecraft, width, height);
         }
      }

   }
}
