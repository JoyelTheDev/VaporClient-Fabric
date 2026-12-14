package xyz.lpvproject.vapor.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.lpvproject.vapor.Client;
import xyz.lpvproject.vapor.screens.animation.Animate;
import xyz.lpvproject.vapor.system.EventManager;
import xyz.lpvproject.vapor.system.event.impl.InteractEvent;

@Mixin(GameRenderer.class)
public class MixinGameRenderer {

    private long lastFrameTime = System.currentTimeMillis();

    @Inject(method = "render", at = @At("HEAD"))
    private void onRenderHead(float partialTick, long nanoTime, boolean renderLevel, CallbackInfo ci) {
        long now = System.currentTimeMillis();
        Animate.FRAME_TIME = (int)(now - lastFrameTime);
        lastFrameTime = now;
    }

    @Inject(method = "pick", at = @At("TAIL"))
    private void onPick(float partialTick, CallbackInfo ci) {
        EventManager em = em();
        if (em == null) return;

        HitResult hit = Minecraft.getInstance().hitResult;
        if (hit instanceof BlockHitResult blockHit) {
            em.checkAndDispatch(new InteractEvent(blockHit, InteractionHand.MAIN_HAND));
        }
    }

    private static EventManager em() {
        Client c = Client.INSTANCE;
        return c == null ? null : c.getEventManager();
    }
}
