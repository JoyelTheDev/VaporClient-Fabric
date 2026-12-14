package xyz.lpvproject.vapor.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Gui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.lpvproject.vapor.Client;
import xyz.lpvproject.vapor.system.EventManager;
import xyz.lpvproject.vapor.system.event.impl.IngameRenderEvent;

@Mixin(Gui.class)
public class MixinGui {

    @Inject(method = "render", at = @At("HEAD"))
    private void onRender(PoseStack poseStack, float partialTick, CallbackInfo ci) {
        EventManager em = em();
        if (em == null) return;
        em.checkAndDispatch(new IngameRenderEvent(poseStack));
    }

    private static EventManager em() {
        Client c = Client.INSTANCE;
        return c == null ? null : c.getEventManager();
    }
}
