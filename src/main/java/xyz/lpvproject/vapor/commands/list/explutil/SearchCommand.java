package xyz.lpvproject.vapor.commands.list.explutil;

import com.google.common.collect.Sets;
import com.viaversion.viaversion.api.minecraft.BlockPosition;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.protocols.v1_8to1_9.packet.ServerboundPackets1_8;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ServerboundSignUpdatePacket;
import net.minecraft.world.level.block.entity.BlockEntityType;
import xyz.lpvproject.vapor.commands.VaporCommand;
import xyz.lpvproject.vapor.features.ICrasher;
import xyz.lpvproject.vapor.features.helper.WorldHelper;
import xyz.lpvproject.vapor.system.CommandManager;
import xyz.lpvproject.vapor.system.enums.EventType;
import xyz.lpvproject.vapor.system.event.impl.SignUpdateEventPre;

public class SearchCommand extends VaporCommand {
   public SearchCommand() {
      super("Look for exploitable entities");
      this.subCommands.put("sign", this);
   }

   public void run(String cmd, String[] args) throws Exception {
      if (args.length == 0) {
         this.alertHelpSubcommands(cmd);
      } else {
         String subCmd = args[0];
         if (!this.subCommands.containsKey(subCmd)) {
            this.alertHelpSubcommands(cmd);
         } else if (args.length < 2) {
            this.alert("Usage: " + CommandManager.commandMarker + cmd + " " + args[0] + " <radius>");
         } else {
            Minecraft mc = this.mc();
            LocalPlayer player = mc.player;
            ClientLevel level = mc.level;
            ClientPacketListener connection = mc.getConnection();
            AtomicInteger size = new AtomicInteger();

            int radius;
            try {
               radius = Integer.parseInt(args[1]);
            } catch (NumberFormatException var18) {
               this.alert("Invalid radius!");
               return;
            }

            this.alert("Searching...");
            switch (subCmd) {
               case "sign":
                  Set<BlockPos> entityPositions = WorldHelper.getTileEntitiesInArea(player.blockPosition(), level, radius, (entity) -> entity.getType() == BlockEntityType.SIGN).keySet();
                  size.set(entityPositions.size());
                  if (size.get() != 0) {
                     Set<BlockPos> lockedPositions = Sets.newHashSet();
                     this.registerEventFutureTask(EventType.SIGN_PRE_UPDATE, (event) -> {
                        BlockPos position = ((SignUpdateEventPre)event).getPosition();
                        if (entityPositions.contains(position)) {
                           entityPositions.remove(position);
                           lockedPositions.add(position);
                        }

                        boolean empty = entityPositions.isEmpty();
                        if (empty) {
                           int var10001 = size.get();
                           this.alert("Found " + var10001 + " sign entities:\n§aEditable: " + String.valueOf(entityPositions) + "\n§eLocked: " + String.valueOf(lockedPositions));
                        }

                        return empty;
                     }, 100, () -> {
                        int var10001 = size.get();
                        this.alert("Found " + var10001 + " sign entities:\n§aEditable: " + String.valueOf(entityPositions) + "\n§eLocked: " + String.valueOf(lockedPositions));
                     });

                     for(BlockPos position : entityPositions) {
                        if (this.protocol() == ProtocolVersion.v1_8) {
                           ByteBuf buf = Unpooled.buffer();
                           Types.VAR_INT.writePrimitive(buf, ServerboundPackets1_8.SIGN_UPDATE.getId());
                           Types.BLOCK_POSITION1_8.write(buf, new BlockPosition(position.getX(), position.getY(), position.getZ()));

                           for(int i = 0; i < 4; ++i) {
                              Types.STRING.write(buf, "null");
                           }

                           connection.getConnection().send(new ICrasher.SneakyBuffer(buf));
                        } else {
                           connection.getConnection().send(new ServerboundSignUpdatePacket(position, "null", "null", "null", "null"));
                        }
                     }
                  }
               default:
                  if (size.get() == 0) {
                     this.alert("No entities found.");
                  }
            }
         }
      }
   }
}
