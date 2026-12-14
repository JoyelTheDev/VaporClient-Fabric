package xyz.lpvproject.vapor.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.lpvproject.vapor.Client;
import xyz.lpvproject.vapor.system.EventManager;
import xyz.lpvproject.vapor.system.event.impl.VelocityEvent;

@Mixin(Entity.class)
public class MixinEntity {

    @Inject(method = "lerpMotion", at = @At("HEAD"), cancellable = true)
    private void onVelocity(double x, double y, double z, CallbackInfo ci) {
        if ((Object) this != Minecraft.getInstance().player) return;

        Client c = Client.INSTANCE;
        EventManager em = c == null ? null : c.getEventManager();
        if (em == null) return;

        Vec3 vel = new Vec3(x, y, z);
        VelocityEvent event = new VelocityEvent(vel);
        em.checkAndDispatch(event);
        if (event.isCancelled()) ci.cancel();
    }
}
