package xyz.lpvproject.vapor.mixin;

import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.connection.UserConnectionImpl;
import com.viaversion.viaversion.protocol.ProtocolPipelineImpl;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.local.LocalChannel;
import net.minecraft.network.Connection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.lpvproject.vapor.system.protocol.VaporVLBPipeline;

@Mixin(Connection.class)
public class MixinConnectionVia {

    @Inject(method = "channelActive", at = @At("TAIL"))
    private void vapor$injectViaPipeline(ChannelHandlerContext ctx, CallbackInfo ci) {
        if (ctx.channel() instanceof LocalChannel) {
            return;
        }
        if (ctx.pipeline().get("via-encoder") != null) {
            return;
        }

        UserConnection user = new UserConnectionImpl(ctx.channel(), true);
        new ProtocolPipelineImpl(user);
        ctx.pipeline().addLast(new VaporVLBPipeline(user));
    }
}
