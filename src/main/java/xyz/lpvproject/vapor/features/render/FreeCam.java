package xyz.lpvproject.vapor.features.render;

import com.mojang.authlib.GameProfile;
import com.mojang.datafixers.util.Pair;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundKeepAlivePacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.player.ProfilePublicKey;
import net.minecraft.world.phys.Vec3;
import xyz.lpvproject.vapor.features.Feature;
import xyz.lpvproject.vapor.features.helper.MotionHelper;
import xyz.lpvproject.vapor.features.settings.type.SliderSetting;
import xyz.lpvproject.vapor.system.event.VaporEvent;
import xyz.lpvproject.vapor.system.event.impl.PacketOutgoingEvent;
import xyz.lpvproject.vapor.system.math.Vector2f;

public class FreeCam extends Feature {
   public final SliderSetting speed = new SliderSetting("Speed", (double)0.5F, 0.1, 10, 0.1, (Pair)null);
   static final int ID = -98765;
   RemotePlayer npc;
   Vec3 startPosition;
   Vec3 startMotion;
   Vector2f startLook;
   boolean startGround;
   int ticks;

   public FreeCam() {
      super("FreeCam", "Explore loaded chunks freely!", Feature.Category.RENDER, true);
   }

   protected void onEnable() {
      Minecraft mc = this.mc();
      LocalPlayer player = mc.player;
      ClientLevel level = player.clientLevel;
      this.startPosition = player.position();
      this.startMotion = player.getDeltaMovement();
      this.startLook = new Vector2f(player.getXRot(), player.getYRot());
      this.startGround = player.isOnGround();
      this.npc = new RemotePlayer(level, new GameProfile((UUID)null, "You"), (ProfilePublicKey)null);
      this.npc.setId(-98765);
      this.npc.moveTo(this.startPosition);
      this.npc.setXRot(this.startLook.getPitch());
      this.npc.setYRot(this.startLook.getYaw());
      level.addPlayer(-98765, this.npc);
   }

   protected void onDisable() {
      Minecraft mc = this.mc();
      LocalPlayer player = mc.player;
      player.setPos(this.startPosition);
      player.lerpMotion(this.startMotion.x, this.startMotion.y, this.startMotion.z);
      player.setXRot(this.startLook.getPitch());
      player.setYRot(this.startLook.getYaw());
      player.clientLevel.removeEntity(-98765, RemovalReason.DISCARDED);
   }

   public void onEvent(VaporEvent event) {
      Minecraft mc = this.mc();
      LocalPlayer player = mc.player;
      switch (event.type) {
         case MOTION_PRE:
            Input input = player.input;
            Vec3 motion = player.getDeltaMovement();
            double speed = this.speed.get().doubleValue();
            double motionY = input.jumping ? speed : (input.shiftKeyDown ? -speed : 0.0D);
            player.setDeltaMovement(motion.x, motionY, motion.z);
            MotionHelper.setMotionSpeed(player, speed);
            if (this.ticks++ % 20 == 0) {
               player.connection.send(new ServerboundMovePlayerPacket.Pos(this.startPosition.x, this.startPosition.y, this.startPosition.z, this.startGround));
            }
            break;
         case PACKET_OUT:
            PacketOutgoingEvent packetEvent = (PacketOutgoingEvent)event;
            Packet<?> packet = packetEvent.getPacket();
            event.setCancelled(!(packet instanceof ServerboundKeepAlivePacket));
            break;
         case PLAYER_PHYSICS:
            event.setCancelled(true);
      }

   }
}
