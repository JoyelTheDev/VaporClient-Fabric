package xyz.lpvproject.vapor.mixin;

import net.minecraft.client.gui.screens.inventory.SignEditScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.lpvproject.vapor.Client;
import xyz.lpvproject.vapor.system.EventManager;
import xyz.lpvproject.vapor.system.event.impl.SignUpdateEventPost;
import xyz.lpvproject.vapor.system.event.impl.SignUpdateEventPre;

@Mixin(SignEditScreen.class)
public class MixinEditSignScreen {

    @Shadow @Final private SignBlockEntity sign;
    @Shadow @Final private String[] messages;

    @Inject(method = "onDone", at = @At("HEAD"), cancellable = true)
    private void onSignPre(CallbackInfo ci) {
        EventManager em = em();
        if (em == null) return;
        SignUpdateEventPre event = new SignUpdateEventPre(this.sign.getBlockPos());
        em.checkAndDispatch(event);
        if (event.isCancelled()) ci.cancel();
    }

    @Inject(method = "onDone", at = @At("TAIL"))
    private void onSignPost(CallbackInfo ci) {
        EventManager em = em();
        if (em == null) return;

        Component[] lines = new Component[4];
        for (int i = 0; i < 4; i++) {
            lines[i] = Component.literal(this.messages != null && this.messages.length > i && this.messages[i] != null ? this.messages[i] : "");
        }

        em.checkAndDispatch(new SignUpdateEventPost(this.sign.getBlockPos(), lines));
    }

    private static EventManager em() {
        Client c = Client.INSTANCE;
        return c == null ? null : c.getEventManager();
    }
}
