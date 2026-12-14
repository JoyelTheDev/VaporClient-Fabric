package xyz.lpvproject.vapor.mixin;

import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.handshake.ClientIntentionPacket;
import net.minecraft.network.ConnectionProtocol;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.lpvproject.vapor.Client;
import xyz.lpvproject.vapor.system.BungeeState;
import xyz.lpvproject.vapor.system.EventManager;
import xyz.lpvproject.vapor.system.event.impl.PacketIncomingEvent;
import xyz.lpvproject.vapor.system.event.impl.PacketOutgoingEvent;

@Mixin(Connection.class)
public class MixinConnection {

    @Inject(method = "send(Lnet/minecraft/network/protocol/Packet;)V", at = @At("HEAD"), cancellable = true)
    private void onSend(Packet<?> packet, CallbackInfo ci) {
        if (BungeeState.enabled
                && packet instanceof ClientIntentionPacket handshake
                && handshake.getIntention() == ConnectionProtocol.LOGIN) {
            handshake.hostName = handshake.getHostName()
                    + "\00" + ((Connection)(Object)this).getRemoteAddress().toString()
                    + "\00" + "00000000-0000-0000-0000-000000000000";
        }

        EventManager em = eventManager();
        if (em == null) return;
        PacketOutgoingEvent event = new PacketOutgoingEvent(packet);
        em.checkAndDispatch(event);
        if (event.isCancelled()) ci.cancel();
    }

    @Inject(method = "channelRead0", at = @At("HEAD"), cancellable = true)
    private void onReceive(io.netty.channel.ChannelHandlerContext ctx, Packet<?> packet, CallbackInfo ci) {
        EventManager em = eventManager();
        if (em == null) return;
        PacketIncomingEvent event = new PacketIncomingEvent(packet, (Connection)(Object)this);
        em.checkAndDispatch(event);
        if (event.isCancelled()) ci.cancel();
    }

    private static EventManager eventManager() {
        Client c = Client.INSTANCE;
        return c == null ? null : c.getEventManager();
    }
}
