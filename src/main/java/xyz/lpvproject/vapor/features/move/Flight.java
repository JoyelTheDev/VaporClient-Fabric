package xyz.lpvproject.vapor.features.move;

import com.mojang.datafixers.util.Pair;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Timer;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.phys.Vec3;
import xyz.lpvproject.vapor.features.Feature;
import xyz.lpvproject.vapor.features.helper.MotionHelper;
import xyz.lpvproject.vapor.features.helper.PositionHelper;
import xyz.lpvproject.vapor.features.helper.WorldHelper;
import xyz.lpvproject.vapor.features.settings.type.BooleanSetting;
import xyz.lpvproject.vapor.features.settings.type.ModeSetting;
import xyz.lpvproject.vapor.features.settings.type.SliderSetting;
import xyz.lpvproject.vapor.system.enums.EventType;
import xyz.lpvproject.vapor.system.event.VaporEvent;
import xyz.lpvproject.vapor.system.event.impl.MotionEventPre;
import xyz.lpvproject.vapor.system.event.impl.PacketIncomingEvent;
import xyz.lpvproject.vapor.system.event.impl.PacketOutgoingEvent;

public class Flight extends Feature {
   public final ModeSetting bypass = new ModeSetting("Bypass mode", new String[]{"Vanilla", "Vulcan"}, (Pair)null);
   public final SliderSetting vanillaSpeed;
   public final BooleanSetting vanillaAntiKick;
   public final ModeSetting vulcanMode;
   public final SliderSetting vulcanSpeed;
   public final BooleanSetting noClipVulcan;
   double startHeight;
   double lastMotionX;
   double lastMotionZ;
   int step;
   boolean vulcanSwitch;
   boolean vulcanDownwards;
   int vulcanResetCnt;

   public Flight() {
      super("Flight", "Spread your wings", Feature.Category.MOVEMENT, true);
      this.vanillaSpeed = new SliderSetting("Speed", (double)1.0F, 0.1, (double)10.0F, 0.1, this.bypass, false, new String[]{"Vanilla"});
      this.vanillaAntiKick = new BooleanSetting("Vanilla antikick", false, this.bypass, false, new String[]{"Vanilla"});
      this.vulcanMode = new ModeSetting("Vulcan mode", new String[]{"Y-Port", "Glide", "Exploit"}, this.bypass, false, new String[]{"Vulcan"});
      this.vulcanSpeed = new SliderSetting("Speed", 3, 1, 10, 1, this.vulcanMode, false, new String[]{"Exploit"});
      this.noClipVulcan = new BooleanSetting("NoClip", false, this.vulcanMode, false, new String[]{"Exploit"});
   }

   protected void onEnable() {
      Minecraft mc = this.mc();
      LocalPlayer player = mc.player;
      Vec3 position = player.position();
      this.step = 0;
      switch (this.bypass.get()) {
         case "Vulcan":
            switch (this.vulcanMode.get()) {
               case "Y-Port":
                  this.vulcanResetCnt = 1;
                  this.vulcanDownwards = false;
                  this.startHeight = PositionHelper.getMathHeight(PositionHelper.Face.DOWN, position.y, (double)0.015625F);
                  break;
               case "Glide":
               case "Exploit":
                  this.vulcanResetCnt = 0;
            }

            this.vulcanSwitch = false;
         default:
      }
   }

   protected void onDisable() {
      Minecraft mc = this.mc();
      LocalPlayer player = mc.player;
      Vec3 motion = player.getDeltaMovement();
      Vec3 position = player.position();
      ClientPacketListener connection = player.connection;
      switch (this.bypass.get()) {
         case "Vulcan":
            switch (this.vulcanMode.get()) {
               case "Y-Port":
                  connection.getConnection().send(new ServerboundMovePlayerPacket.StatusOnly(false));
                  player.lerpMotion(motion.x, -0.147000003, motion.z);
                  break;
               case "Exploit":
                  mc.timer.msPerTick = 50.0F;
                  AtomicBoolean released = new AtomicBoolean();
                  AtomicInteger ticks = new AtomicInteger();
                  this.setEventFutureTask(EventType.PACKET_IN, (event) -> {
                     PacketIncomingEvent packetInEvent = (PacketIncomingEvent)event;
                     Packet<?> packet = packetInEvent.getPacket();
                     if (released.get()) {
                        return true;
                     } else {
                        boolean value = false;
                        if (packet instanceof ClientboundPlayerPositionPacket) {
                           ClientboundPlayerPositionPacket pos = (ClientboundPlayerPositionPacket)packet;
                           released.set(position.distanceToSqr(pos.getX(), position.y, pos.getZ()) <= (double)3.0F);
                           packetInEvent.setCancelled(!(value = released.get()));
                        }

                        return value;
                     }
                  });
                  this.setEventFutureTask(EventType.PACKET_OUT, (event) -> {
                     PacketOutgoingEvent packetOutEvent = (PacketOutgoingEvent)event;
                     boolean value = released.get();
                     packetOutEvent.setCancelled(!value);
                     return value;
                  });

                  for(int i = 0; i < 10; ++i) {
                     connection.getConnection().send(new ServerboundMovePlayerPacket.StatusOnly(false));
                  }

                  BlockPos blockPos = player.blockPosition();
                  double offset = (double)0.0F;
                  double blockY = WorldHelper.getGroundY(player.level, blockPos);

                  for(int i = 0; i < 20; ++i) {
                     if (i <= 12) {
                        offset = (double)0.171875F * (double)i + (this.vulcanSwitch ? (double)0.015625F : (double)0.0F);
                     }

                     connection.getConnection().send(new ServerboundMovePlayerPacket.Pos(position.x, blockY + offset, position.z, true));
                     this.vulcanSwitch = !this.vulcanSwitch;
                  }

                  this.setEventFutureTask(EventType.MOTION_PRE, (event) -> {
                     boolean value = released.get();
                     if (ticks.incrementAndGet() > 40 && !value) {
                        released.set(true);
                        return true;
                     } else {
                        player.lerpMotion((double)0.0F, (double)0.0F, (double)0.0F);
                        return value;
                     }
                  });
            }
         default:
      }
   }

   public void onEvent(VaporEvent event) {
      Minecraft mc = this.mc();
      LocalPlayer player = mc.player;
      if (player != null) {
         Vec3 motion = player.getDeltaMovement();
         Input input = player.input;
         Timer timer = mc.timer;
         ClientPacketListener connection = player.connection;
         switch (this.bypass.get()) {
            case "Vanilla":
               if (event.type == EventType.MOTION_PRE) {
                  double speed = this.vanillaSpeed.get().doubleValue();
                  boolean antikick = this.vanillaAntiKick.get();
                  boolean jumping = input.jumping;
                  boolean shifting = input.shiftKeyDown;
                  double motionY = jumping ? speed : (shifting ? -speed : (antikick ? -0.25D : 0.0D));
                  if (!jumping && !shifting && antikick && !player.isOnGround() && this.step++ == 6) {
                     motionY = 1.5D;
                     this.step = 0;
                  }

                  player.setDeltaMovement(motion.x, motionY, motion.z);
                  MotionHelper.setMotionSpeed(player, speed);
               }
               break;
            case "Vulcan":
               switch (this.vulcanMode.get()) {
                  case "Y-Port":
                     if (event.type != EventType.MOTION_PRE) {
                        return;
                     }

                     MotionEventPre yPortEvent = (MotionEventPre)event;
                     boolean ground = yPortEvent.getGround();
                     boolean downwards = input.shiftKeyDown;
                     boolean upwards = input.jumping;
                     if (ground) {
                        return;
                     }

                     double currentY = yPortEvent.getPos().y;
                     if (this.vulcanDownwards && !downwards) {
                        this.startHeight = PositionHelper.getMathHeight(PositionHelper.Face.DOWN, currentY, (double)0.015625F);
                        this.vulcanDownwards = false;
                        ++this.vulcanResetCnt;
                        --this.step;
                     }

                     double motionX = motion.x;
                     double motionY = (double)0.0F;
                     double motionZ = motion.z;
                     double deltaY = currentY - this.startHeight;
                     ++this.step;
                     switch (this.step) {
                        case 1:
                           if (ground || !(deltaY < 0.073)) {
                              return;
                           }

                           if (deltaY > (double)0.0F || this.vulcanResetCnt > 1) {
                              motionY = -deltaY;
                           }

                           this.vulcanSwitch = true;
                           break;
                        case 2:
                           yPortEvent.forcePacket(new ServerboundMovePlayerPacket.StatusOnly(false));
                           break;
                        case 3:
                           this.lastMotionX = motionX;
                           this.lastMotionZ = motionZ;
                           motionY = -deltaY + (this.vulcanSwitch ? (double)0.015625F : (upwards ? (double)0.5F : (double)0.0625F));
                           if (upwards) {
                              this.startHeight = currentY + motionY;
                           }
                           break;
                        case 4:
                           this.vulcanSwitch = !this.vulcanSwitch;
                           yPortEvent.setGround(!this.vulcanDownwards || !downwards);
                           motionX = this.lastMotionX * 0.88;
                           motionY = downwards ? (this.vulcanSwitch ? -0.097000002 : -0.147000003) : -0.097000002;
                           motionZ = this.lastMotionZ * 0.88;
                           this.vulcanDownwards = downwards;
                           if (downwards) {
                              --this.step;
                           } else {
                              this.step = 1;
                           }
                     }

                     player.lerpMotion(motionX, motionY, motionZ);
                     return;
                  case "Glide":
                     if (event.type == EventType.MOTION_PRE) {
                        MotionEventPre glideEvent = (MotionEventPre)event;
                        Vec3 position = glideEvent.getPos();
                        boolean ascending = this.step++ < 6;
                        switch (this.step) {
                           case 1 -> player.jumpFromGround();
                           case 2 -> player.setPos(position.x, PositionHelper.getPlainHeigth(PositionHelper.Face.DOWN, position.y), position.z);
                        }

                        double glideY = ascending ? (this.vulcanSwitch ? 0.1875D : 9.0D) : (this.vulcanSwitch ? -0.097000002D : -0.147000003D);
                        player.setDeltaMovement(motion.x, glideY, motion.z);
                        glideEvent.setGround(ascending);
                        this.vulcanSwitch = !this.vulcanSwitch;
                     }

                     return;
                  case "Exploit":
                     boolean vulnerable = this.vulcanResetCnt > 10;
                     boolean noclip = this.noClipVulcan.get();
                     switch (event.type) {
                        case MOTION_PRE:
                           MotionEventPre exploitEvent = (MotionEventPre)event;
                           exploitEvent.setGround(true);
                           this.vulcanSwitch = !this.vulcanSwitch;
                           if (vulnerable) {
                              timer.msPerTick = 50.0F / (float)this.vulcanSpeed.get().intValue();
                           }

                           if (noclip) {
                              Vec3 position = exploitEvent.getPos();
                              double y = position.y;
                              if (y % (double)0.015625F != (double)0.0F) {
                                 double fixedY = PositionHelper.getMathHeight(PositionHelper.Face.DOWN, y, (double)0.015625F);
                                 player.setPos(position.x, fixedY, position.z);
                              }
                           }

                           double exploitY = input.jumping ? (this.vulcanSwitch ? 0.171875D : 0.1875D) : (input.shiftKeyDown ? -0.5D : 0.0D);
                           player.setDeltaMovement(motion.x, exploitY, motion.z);
                           MotionHelper.setMotionSpeed(player, (double)0.25F);
                           return;
                        case TELEPORT:
                           event.setCancelled(true);
                           ++this.vulcanResetCnt;
                           return;
                        case PLAYER_PHYSICS:
                           event.setCancelled(noclip && vulnerable);
                           return;
                     }
                  default:
                     return;
               }
            case "Grim":
               switch (event.type) {
                  case MOTION_PRE:
                  default:
                     break;
                  case PACKET_IN:
                     PacketIncomingEvent preDecode = (PacketIncomingEvent)event;
                     Packet<?> packet = preDecode.getPacket();
                     if (packet instanceof ClientboundSetEntityMotionPacket) {
                        preDecode.setCancelled(true);
                     } else if (packet instanceof ClientboundPlayerPositionPacket) {
                        ClientboundPlayerPositionPacket pos = (ClientboundPlayerPositionPacket)packet;
                        this.debug(new Object[]{pos.getX(), pos.getY(), pos.getZ()});
                        preDecode.setCancelled(true);
                     }
               }
         }

      }
   }
}
