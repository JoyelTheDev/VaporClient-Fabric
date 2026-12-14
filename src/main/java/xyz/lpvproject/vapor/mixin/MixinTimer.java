package xyz.lpvproject.vapor.mixin;

import net.minecraft.client.Timer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Timer.class)
public class MixinTimer {

    @Shadow
    public float msPerTick;

    public void multiplier(float value) {
        this.msPerTick = 50.0F / value;
    }
}
