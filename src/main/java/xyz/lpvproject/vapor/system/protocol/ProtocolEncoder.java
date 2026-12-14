package xyz.lpvproject.vapor.system.protocol;

import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.exception.CancelCodecException;
import com.viaversion.viaversion.exception.CancelEncoderException;
import com.viaversion.viaversion.util.PipelineUtil;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.handler.codec.MessageToMessageEncoder;
import java.util.List;

@Sharable
public class ProtocolEncoder extends MessageToMessageEncoder<ByteBuf> {
   final UserConnection info;

   public ProtocolEncoder(UserConnection info) {
      this.info = info;
   }

   public void transform(ByteBuf origin) throws Exception {
      this.info.transformOutgoing(origin, CancelEncoderException::generate);
   }

   public void encode(ChannelHandlerContext ctx, ByteBuf bytebuf, List<Object> out) throws Exception {
      if (!this.info.checkOutgoingPacket()) {
         throw CancelEncoderException.generate((Throwable)null);
      } else if (!this.info.shouldTransformPacket()) {
         out.add(bytebuf.retain());
      } else {
         ByteBuf transformedBuf = ctx.alloc().buffer().writeBytes(bytebuf);

         try {
            this.transform(transformedBuf);
            out.add(transformedBuf.retain());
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
