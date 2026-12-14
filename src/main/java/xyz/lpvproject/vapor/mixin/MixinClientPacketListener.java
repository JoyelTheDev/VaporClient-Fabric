package xyz.lpvproject.vapor.mixin;

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundContainerClosePacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.world.inventory.MenuType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.lpvproject.vapor.Client;
import xyz.lpvproject.vapor.system.EventManager;
import xyz.lpvproject.vapor.system.event.impl.ContainerCloseEvent;
import xyz.lpvproject.vapor.system.event.impl.ContainerStorageSetEvent;
import xyz.lpvproject.vapor.system.event.impl.OpenContainerEvent;
import xyz.lpvproject.vapor.system.event.impl.SystemChatEvent;
import xyz.lpvproject.vapor.system.event.impl.TeleportEvent;

@Mixin(ClientPacketListener.class)
public class MixinClientPacketListener {

    @Inject(method = "handleOpenScreen", at = @At("HEAD"), cancellable = true)
    private void onOpenScreen(ClientboundOpenScreenPacket packet, CallbackInfo ci) {
        EventManager em = em();
        if (em == null) return;
        MenuType<?> type = packet.getType();
        String title = packet.getTitle().getString();
        int id = packet.getContainerId();
        OpenContainerEvent event = new OpenContainerEvent(title, type, id);
        em.checkAndDispatch(event);
        if (event.isSilent()) ci.cancel();
    }

    @Inject(method = "handleContainerClose", at = @At("HEAD"))
    private void onContainerClose(ClientboundContainerClosePacket packet, CallbackInfo ci) {
        EventManager em = em();
        if (em == null) return;
        em.checkAndDispatch(new ContainerCloseEvent(packet.getContainerId(), true));
    }

    @Inject(method = "handleContainerContent", at = @At("HEAD"))
    private void onContainerContent(ClientboundContainerSetContentPacket packet, CallbackInfo ci) {
        EventManager em = em();
        if (em == null) return;
        em.checkAndDispatch(new ContainerStorageSetEvent(packet.getContainerId(), packet.getItems()));
    }

    @Inject(method = "handleSystemChat", at = @At("HEAD"), cancellable = true)
    private void onSystemChat(ClientboundSystemChatPacket packet, CallbackInfo ci) {
        EventManager em = em();
        if (em == null) return;
        SystemChatEvent event = new SystemChatEvent(Component.Serializer.toJson(packet.content()));
        em.checkAndDispatch(event);
        if (event.isCancelled()) ci.cancel();
    }

    @Inject(method = "handleMovePlayer", at = @At("HEAD"), cancellable = true)
    private void onPlayerPosition(ClientboundPlayerPositionPacket packet, CallbackInfo ci) {
        EventManager em = em();
        if (em == null) return;
        TeleportEvent event = new TeleportEvent(packet.getX(), packet.getY(), packet.getZ(), packet.getYRot(), packet.getXRot());
        em.checkAndDispatch(event);
    }

    private static EventManager em() {
        Client c = Client.INSTANCE;
        return c == null ? null : c.getEventManager();
    }
}
