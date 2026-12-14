package xyz.lpvproject.vapor.mixin;

import net.minecraft.client.KeyboardHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.lpvproject.vapor.Client;
import xyz.lpvproject.vapor.system.EventManager;
import xyz.lpvproject.vapor.system.event.impl.KeyboardEvent;

@Mixin(KeyboardHandler.class)
public class MixinKeyboardHandler {

    @Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
    private void onKeyPress(long windowPtr, int key, int scanCode, int action, int modifiers, CallbackInfo ci) {
        if (action == 1) { // GLFW_PRESS
            EventManager em = em();
            if (em == null) return;
            KeyboardEvent event = new KeyboardEvent(key);
            em.checkAndDispatch(event);
            if (event.isCancelled()) ci.cancel();
        }
    }

    private static EventManager em() {
        Client c = Client.INSTANCE;
        return c == null ? null : c.getEventManager();
    }
}
