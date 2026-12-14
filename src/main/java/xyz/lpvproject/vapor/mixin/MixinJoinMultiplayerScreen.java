package xyz.lpvproject.vapor.mixin;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.lpvproject.vapor.screens.ForgeSpoofScreen;
import xyz.lpvproject.vapor.screens.widgets.RedButton;
import xyz.lpvproject.vapor.screens.widgets.protocol.ProtocolSlider;
import xyz.lpvproject.vapor.system.BungeeState;
import xyz.lpvproject.vapor.system.enums.CustomFont;
import xyz.lpvproject.vapor.system.enums.StaticScreen;

@Mixin(JoinMultiplayerScreen.class)
public abstract class MixinJoinMultiplayerScreen extends Screen {

    protected MixinJoinMultiplayerScreen() {
        super(Component.empty());
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void onInit(CallbackInfo ci) {
        this.addRenderableWidget(new ProtocolSlider(5, 5, 100, 20));

        this.addRenderableWidget(new RedButton(5, 30, 120, 20,
                Component.literal("Forge Spoof"),
                CustomFont.SF_REGULAR.S18,
                (button) -> this.minecraft.setScreen((ForgeSpoofScreen) StaticScreen.FORGE_SCREEN.getScreen())));

        this.addRenderableWidget(new RedButton(5, 55, 120, 20,
                Component.literal("Bungee Spoof: " + (BungeeState.enabled ? "Yes" : "No")),
                CustomFont.SF_REGULAR.S18,
                (button) -> {
                    BungeeState.enabled = !BungeeState.enabled;
                    button.setMessage(Component.literal("Bungee Spoof: " + (BungeeState.enabled ? "Yes" : "No")));
                }));
    }
}
