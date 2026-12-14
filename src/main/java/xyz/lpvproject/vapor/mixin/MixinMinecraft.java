package xyz.lpvproject.vapor.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.lpvproject.vapor.Client;
import xyz.lpvproject.vapor.screens.TitleScreen;
import xyz.lpvproject.vapor.system.EventManager;
import xyz.lpvproject.vapor.system.event.impl.OpenScreenEvent;

@Mixin(Minecraft.class)
public class MixinMinecraft {

    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void onSetScreen(Screen screen, CallbackInfo ci) {
        Minecraft mc = (Minecraft) (Object) this;
        if (screen instanceof net.minecraft.client.gui.screens.TitleScreen
                || (screen == null && mc.level == null)) {
            mc.setScreen(new TitleScreen());
            ci.cancel();
            return;
        }

        EventManager em = em();
        if (em == null) return;
        OpenScreenEvent event = new OpenScreenEvent(screen);
        em.checkAndDispatch(event);
        if (event.isCancelled()) ci.cancel();
    }

    private static EventManager em() {
        Client c = Client.INSTANCE;
        return c == null ? null : c.getEventManager();
    }
}
