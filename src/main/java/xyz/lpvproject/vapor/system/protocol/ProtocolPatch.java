package xyz.lpvproject.vapor.system.protocol;

import com.google.common.base.Joiner;
import com.viaversion.nbt.tag.ByteTag;
import com.viaversion.nbt.tag.CompoundTag;
import com.viaversion.nbt.tag.IntTag;
import com.viaversion.nbt.tag.ListTag;
import com.viaversion.nbt.tag.NumberTag;
import com.viaversion.nbt.tag.StringTag;
import com.viaversion.viaversion.api.Via;
import com.viaversion.viaversion.api.minecraft.item.DataItem;
import com.viaversion.viaversion.api.minecraft.item.Item;
import com.viaversion.viaversion.api.protocol.AbstractProtocol;
import com.viaversion.viaversion.api.protocol.packet.PacketType;
import com.viaversion.viaversion.api.protocol.packet.State;
import com.viaversion.viaversion.api.protocol.remapper.PacketHandlers;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.api.type.types.StringType;
import com.viaversion.viaversion.protocols.v1_12_2to1_13.Protocol1_12_2To1_13;
import com.viaversion.viaversion.protocols.v1_12_2to1_13.data.SoundSource1_12_2;
import com.viaversion.viaversion.protocols.v1_12_2to1_13.packet.ClientboundPackets1_13;
import com.viaversion.viaversion.protocols.v1_12_2to1_13.packet.ServerboundPackets1_13;
import com.viaversion.viaversion.protocols.v1_12_2to1_13.rewriter.ItemPacketRewriter1_13;
import com.viaversion.viaversion.protocols.v1_12to1_12_1.packet.ClientboundPackets1_12_1;
import com.viaversion.viaversion.protocols.v1_12to1_12_1.packet.ServerboundPackets1_12_1;
import com.viaversion.viaversion.protocols.v1_13_2to1_14.Protocol1_13_2To1_14;
import com.viaversion.viaversion.protocols.v1_13_2to1_14.packet.ServerboundPackets1_14;
import com.viaversion.viaversion.protocols.v1_16_4to1_17.packet.ServerboundPackets1_17;
import com.viaversion.viaversion.protocols.v1_17to1_17_1.Protocol1_17To1_17_1;
import com.viaversion.viaversion.protocols.v1_8to1_9.Protocol1_8To1_9;
import com.viaversion.viaversion.protocols.v1_8to1_9.packet.ServerboundPackets1_8;
import com.viaversion.viaversion.protocols.v1_8to1_9.packet.ServerboundPackets1_9;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public enum ProtocolPatch {
   CUSTOM_PAYLOAD_1_13_IGNORING_CUSTOM_CHANNEL_CLIENTBOUND(State.PLAY, Protocol1_12_2To1_13.class, ClientboundPackets1_13.CUSTOM_PAYLOAD, ClientboundPackets1_12_1.CUSTOM_PAYLOAD, new PacketHandlers() {
      public void register() {
         this.map(Types.STRING);
         this.handlerSoftFail((wrapper) -> {
            String channel = (String)wrapper.get(Types.STRING, 0);
            if (channel.equals("MC|StopSound")) {
               String originalSource = (String)wrapper.read(Types.STRING);
               String originalSound = (String)wrapper.read(Types.STRING);
               wrapper.clearPacket();
               wrapper.setPacketType(ClientboundPackets1_13.STOP_SOUND);
               byte flags = 0;
               wrapper.write(Types.BYTE, flags);
               if (!originalSource.isEmpty()) {
                  flags = (byte)(flags | 1);
                  Optional<SoundSource1_12_2> finalSource = SoundSource1_12_2.findBySource(originalSource);
                  if (finalSource.isEmpty()) {
                     if (!Via.getConfig().isSuppressConversionWarnings()) {
                        Protocol1_12_2To1_13.LOGGER.warning("Could not handle unknown sound source " + originalSource + " falling back to default: master");
                     }

                     finalSource = Optional.of(SoundSource1_12_2.MASTER);
                  }

                  wrapper.write(Types.VAR_INT, ((SoundSource1_12_2)finalSource.get()).getId());
               }

               if (!originalSound.isEmpty()) {
                  flags = (byte)(flags | 2);
                  wrapper.write(Types.STRING, originalSound);
               }

               wrapper.set(Types.BYTE, 0, flags);
            } else {
               if (channel.equals("MC|TrList")) {
                  channel = "minecraft:trader_list";
                  ((Protocol1_12_2To1_13)Via.getManager().getProtocolManager().getProtocol(Protocol1_12_2To1_13.class)).getItemRewriter().handleTradeList(wrapper);
               } else {
                  channel = ItemPacketRewriter1_13.getNewPluginChannelId(channel);
                  if (channel == null) {
                     if (!Via.getConfig().isSuppressConversionWarnings()) {
                        Protocol1_12_2To1_13.LOGGER.warning("Ignoring clientbound plugin message with channel: " + channel);
                     }

                     wrapper.cancel();
                     return;
                  }

                  if (channel.equals("minecraft:register") || channel.equals("minecraft:unregister")) {
                     String[] channels = (new String((byte[])wrapper.read(Types.REMAINING_BYTES), StandardCharsets.UTF_8)).split("\u0000");
                     List<String> rewrittenChannels = new ArrayList();

                     for(String s : channels) {
                        String rewritten = ItemPacketRewriter1_13.getNewPluginChannelId(s);
                        rewrittenChannels.add(rewritten != null ? rewritten : s);
                     }

                     if (rewrittenChannels.isEmpty()) {
                        wrapper.cancel();
                        return;
                     }

                     wrapper.write(Types.REMAINING_BYTES, Joiner.on('\u0000').join(rewrittenChannels).getBytes(StandardCharsets.UTF_8));
                  }
               }

               wrapper.set(Types.STRING, 0, channel);
            }
         });
      }
   }),
   CUSTOM_PAYLOAD_1_13_IGNORING_CUSTOM_CHANNEL_SERVERBOUND(State.PLAY, Protocol1_12_2To1_13.class, ServerboundPackets1_12_1.CUSTOM_PAYLOAD, ServerboundPackets1_13.CUSTOM_PAYLOAD, new PacketHandlers() {
      public void register() {
         this.map(Types.STRING);
         this.map(Types.REMAINING_BYTES);
         this.handler((wrapper) -> {
            String channel = (String)wrapper.get(Types.STRING, 0);
            String old = channel;
            channel = ItemPacketRewriter1_13.getOldPluginChannelId(channel);
            if (channel == null) {
               channel = old;
            }

            wrapper.set(Types.STRING, 0, channel);
         });
      }
   }),
   EDIT_BOOK_1_17_PAGE_TITLE_LENGTH_LIMIT_AND_RESOLVED_FIX(State.PLAY, Protocol1_17To1_17_1.class, ServerboundPackets1_17.EDIT_BOOK, ServerboundPackets1_17.EDIT_BOOK, new PacketHandlers() {
      protected void register() {
         this.handler((wrapper) -> {
            int slot = (Integer)wrapper.read(Types.VAR_INT);
            boolean writableResolved = slot == -10;
            boolean writtenResolved = slot == -12;
            boolean writtenUnresolved = slot == -13;
            boolean writableBSignResolved = slot == -15;
            boolean writableBSignUnresolved = slot == -16;
            boolean writableLpx = slot == -17;
            boolean writableBSignLpx = slot == -18;
            CompoundTag tag = new CompoundTag();
            Item item = new DataItem(!writtenResolved && !writtenUnresolved ? 942 : 943, (byte)1, (short)0, tag);
            wrapper.write(Types.ITEM1_13_2, item);
            int pages = (Integer)wrapper.read(Types.VAR_INT);
            ListTag<StringTag> pagesTag = new ListTag(StringTag.class);

            for(int i = 0; i < pages; ++i) {
               String page = (String)wrapper.read(new StringType(Integer.MAX_VALUE));
               pagesTag.add(new StringTag(page));
            }

            if (pagesTag.isEmpty()) {
               pagesTag.add(new StringTag(""));
            }

            tag.put("pages", pagesTag);
            if (writableBSignResolved || writableBSignUnresolved || writableBSignLpx) {
               tag.put("title", new StringTag("0"));
               tag.put("author", new StringTag("0"));
            }

            wrapper.write(Types.BOOLEAN, (Boolean)wrapper.read(Types.BOOLEAN));
            NumberTag resolvedTag;
            if (!writableLpx && !writableBSignLpx) {
               resolvedTag = new ByteTag((byte)(!writableResolved && !writableBSignResolved ? 0 : 1));
            } else {
               resolvedTag = new IntTag(1);
            }

            if (writableResolved || writtenUnresolved || writableBSignResolved || writableLpx || writableBSignLpx) {
               tag.put("resolved", resolvedTag);
            }

            wrapper.write(Types.VAR_INT, slot < 0 ? 0 : slot);
         });
      }
   }),
   EDIT_BOOK_1_14_PAGE_LIMIT(State.PLAY, Protocol1_13_2To1_14.class, ServerboundPackets1_13.EDIT_BOOK, ServerboundPackets1_14.EDIT_BOOK, new PacketHandlers() {
      public void register() {
         this.handler((wrapper) -> {
            Item item = (Item)wrapper.passthrough(Types.ITEM1_13_2);
            ((Protocol1_13_2To1_14)Via.getManager().getProtocolManager().getProtocol(Protocol1_13_2To1_14.class)).getItemRewriter().handleItemToServer(wrapper.user(), item);
            if (item != null) {
               CompoundTag tag = item.tag();
               if (tag != null) {
                  if (tag.contains("display")) {
                     CompoundTag displayTag = (CompoundTag)tag.get("display");
                     if (displayTag.contains("ArgonLore")) {
                        displayTag.put("Lore", displayTag.remove("ArgonLore"));
                     }
                  }

                  ListTag<StringTag> pages = tag.getListTag("pages", StringTag.class);
                  if (pages == null) {
                     tag.put("pages", new ListTag(Collections.singletonList(new StringTag())));
                  }

               }
            }
         });
      }
   }),
   AUTOMATIC_SET_WRITTEN_WHEN_SIGNING_1_8(State.PLAY, Protocol1_8To1_9.class, ServerboundPackets1_8.CUSTOM_PAYLOAD, ServerboundPackets1_9.CUSTOM_PAYLOAD, new PacketHandlers() {
      public void register() {
         this.map(Types.STRING);
         this.handler((wrapper) -> {
            String name = (String)wrapper.get(Types.STRING, 0);
            if (name.equalsIgnoreCase("MC|AutoCmd")) {
               wrapper.set(Types.STRING, 0, "MC|AdvCdm");
               wrapper.write(Types.BYTE, (byte)0);
               wrapper.passthrough(Types.INT);
               wrapper.passthrough(Types.INT);
               wrapper.passthrough(Types.INT);
               wrapper.passthrough(Types.STRING);
               wrapper.passthrough(Types.BOOLEAN);
               wrapper.clearInputBuffer();
            }

            if (name.equalsIgnoreCase("MC|AdvCmd")) {
               wrapper.set(Types.STRING, 0, "MC|AdvCdm");
            }

         });
      }
   }),
   OUTGOING_BROKEN_SIGN_FIX_1_9_TO_1_8(State.PLAY, Protocol1_8To1_9.class, ServerboundPackets1_8.SIGN_UPDATE, ServerboundPackets1_9.SIGN_UPDATE, new PacketHandlers() {
      protected void register() {
         this.map(Types.BLOCK_POSITION1_8);

         for(int i = 0; i < 4; ++i) {
            this.map(Types.STRING);
         }

      }
   });

   final State state;
   final AbstractProtocol<?, ?, ?, ?> protocol;
   final PacketType origin;
   final PacketType transformed;
   final PacketHandlers handlers;

   private ProtocolPatch(State state, Class<? extends AbstractProtocol<?, ?, ?, ?>> protocol, PacketType origin, PacketType transformed, PacketHandlers handlers) {
      this.state = state;
      this.protocol = (AbstractProtocol)Via.getManager().getProtocolManager().getProtocol(protocol);
      this.origin = origin;
      this.transformed = transformed;
      this.handlers = handlers;
   }

   public void register() {
      switch (this.origin.direction()) {
         case SERVERBOUND -> this.protocol.registerServerbound(this.state, this.transformed.getId(), this.origin.getId(), this.handlers, true);
         case CLIENTBOUND -> this.protocol.registerClientbound(this.state, this.transformed.getId(), this.origin.getId(), this.handlers, true);
      }

   }

   public AbstractProtocol<?, ?, ?, ?> getPatchedProtocol() {
      return this.protocol;
   }

   // $FF: synthetic method
   private static ProtocolPatch[] $values() {
      return new ProtocolPatch[]{CUSTOM_PAYLOAD_1_13_IGNORING_CUSTOM_CHANNEL_CLIENTBOUND, CUSTOM_PAYLOAD_1_13_IGNORING_CUSTOM_CHANNEL_SERVERBOUND, EDIT_BOOK_1_17_PAGE_TITLE_LENGTH_LIMIT_AND_RESOLVED_FIX, EDIT_BOOK_1_14_PAGE_LIMIT, AUTOMATIC_SET_WRITTEN_WHEN_SIGNING_1_8, OUTGOING_BROKEN_SIGN_FIX_1_9_TO_1_8};
   }
}
