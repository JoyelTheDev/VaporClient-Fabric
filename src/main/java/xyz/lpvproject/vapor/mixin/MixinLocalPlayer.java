package xyz.lpvproject.vapor.mixin;

import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.lpvproject.vapor.Client;
import xyz.lpvproject.vapor.system.EventManager;
import xyz.lpvproject.vapor.system.event.impl.MotionEventPost;
import xyz.lpvproject.vapor.system.event.impl.MotionEventPre;
import xyz.lpvproject.vapor.system.event.impl.PlayerPhysicsEvent;
import xyz.lpvproject.vapor.system.math.Vector2f;

@Mixin(LocalPlayer.class)
public class MixinLocalPlayer {

    @Inject(method = "tick", at = @At("HEAD"))
    private void motionPre(CallbackInfo ci) {
        EventManager em = em();
        if (em == null) return;
        LocalPlayer self = (LocalPlayer)(Object)this;
        Vector2f look = new Vector2f(self.getXRot(), self.getYRot());
        MotionEventPre event = new MotionEventPre(self.position(), look, self.isOnGround());
        em.checkAndDispatch(event);
        if (look.getPitch() != self.getXRot()) self.setXRot(look.getPitch());
        if (look.getYaw() != self.getYRot())   self.setYRot(look.getYaw());
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void motionPost(CallbackInfo ci) {
        EventManager em = em();
        if (em == null) return;
        LocalPlayer self = (LocalPlayer)(Object)this;
        Vector2f look = new Vector2f(self.getXRot(), self.getYRot());
        em.checkAndDispatch(new MotionEventPost(self.position(), look, self.isOnGround()));
    }

    @Inject(method = "aiStep", at = @At("HEAD"))
    private void playerPhysics(CallbackInfo ci) {
        EventManager em = em();
        if (em == null) return;
        em.checkAndDispatch(new PlayerPhysicsEvent());
    }

    private static EventManager em() {
        Client c = Client.INSTANCE;
        return c == null ? null : c.getEventManager();
    }
}
