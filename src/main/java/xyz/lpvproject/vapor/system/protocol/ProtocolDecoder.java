package xyz.lpvproject.vapor.system.protocol;

import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.exception.CancelCodecException;
import com.viaversion.viaversion.exception.CancelDecoderException;
import com.viaversion.viaversion.util.PipelineUtil;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageDecoder;
import java.util.List;
import xyz.lpvproject.vapor.Client;
import xyz.lpvproject.vapor.screens.ForgeSpoofScreen;
import xyz.lpvproject.vapor.system.enums.StaticScreen;
import xyz.lpvproject.vapor.system.event.impl.PacketPreTransformationIncomingEvent;

public class ProtocolDecoder extends MessageToMessageDecoder<ByteBuf> {
   final UserConnection info;
   boolean handledCompression;

   public ProtocolDecoder(UserConnection info) {
      this.info = info;
   }

   public UserConnection getInfo() {
      return this.info;
   }

   protected void decode(ChannelHandlerContext ctx, ByteBuf bytebuf, List<Object> out) throws Exception {
      PacketPreTransformationIncomingEvent preTransform = new PacketPreTransformationIncomingEvent(this.info, bytebuf.copy().retain());
      Client.INSTANCE.getEventManager().checkAndDispatch(preTransform);
      if (preTransform.isCancelled()) {
         bytebuf.readBytes(bytebuf.readableBytes());
      } else if (!this.info.checkIncomingPacket()) {
         throw CancelDecoderException.generate((Throwable)null);
      } else if (!this.info.shouldTransformPacket()) {
         out.add(bytebuf.retain());
      } else {
         ByteBuf transformedBuf = ctx.alloc().buffer().writeBytes(bytebuf);

         try {
            this.info.transformIncoming(transformedBuf, CancelDecoderException::generate);
            out.add(transformedBuf.retain());
         } catch (Exception exception) {
            if (!((ForgeSpoofScreen)StaticScreen.FORGE_SCREEN.getScreen()).isForgeSpoofEnabled()) {
               throw exception;
            }
         } finally {
            transformedBuf.release();
         }

      }
   }

   public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
      if (!PipelineUtil.containsCause(cause, CancelCodecException.class)) {
         super.exceptionCaught(ctx, cause);
      }
   }
}
