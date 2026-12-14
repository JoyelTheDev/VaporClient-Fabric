package xyz.lpvproject.vapor.mixin;

import net.minecraft.client.MouseHandler;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.lpvproject.vapor.Client;
import xyz.lpvproject.vapor.system.EventManager;
import xyz.lpvproject.vapor.system.event.impl.KeyboardEvent;

@Mixin(MouseHandler.class)
public class MixinMouseHandler {

    @Inject(method = "onPress", at = @At("HEAD"), cancellable = true)
    private void onMousePress(long windowPtr, int button, int action, int modifiers, CallbackInfo ci) {
        if (action != GLFW.GLFW_PRESS) return;
        EventManager em = em();
        if (em == null) return;
        KeyboardEvent event = new KeyboardEvent(1000 + button);
        em.checkAndDispatch(event);
        if (event.isCancelled()) ci.cancel();
    }

    private static EventManager em() {
        Client c = Client.INSTANCE;
        return c == null ? null : c.getEventManager();
    }
}
