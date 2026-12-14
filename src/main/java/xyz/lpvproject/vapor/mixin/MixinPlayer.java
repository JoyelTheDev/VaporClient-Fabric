package xyz.lpvproject.vapor.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.lpvproject.vapor.Client;
import xyz.lpvproject.vapor.system.EventManager;
import xyz.lpvproject.vapor.system.event.impl.JumpEvent;
import xyz.lpvproject.vapor.system.event.impl.VehicleMoveEventPre;

@Mixin(Player.class)
public class MixinPlayer {

    @Inject(method = "jumpFromGround", at = @At("HEAD"), cancellable = true)
    private void onJump(CallbackInfo ci) {
        if ((Object) this != Minecraft.getInstance().player) return;

        Client c = Client.INSTANCE;
        EventManager em = c == null ? null : c.getEventManager();
        if (em == null) return;

        JumpEvent event = new JumpEvent();
        em.checkAndDispatch(event);
        if (event.isCancelled()) ci.cancel();
    }

    @Inject(method = "rideTick", at = @At("HEAD"))
    private void onRideTick(CallbackInfo ci) {
        if ((Object) this != Minecraft.getInstance().player) return;

        Client c = Client.INSTANCE;
        EventManager em = c == null ? null : c.getEventManager();
        if (em == null) return;

        em.checkAndDispatch(new VehicleMoveEventPre());
    }
}
