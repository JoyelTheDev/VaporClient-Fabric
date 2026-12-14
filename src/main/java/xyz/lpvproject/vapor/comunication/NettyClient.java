package xyz.lpvproject.vapor.comunication;

import com.mojang.blaze3d.systems.RenderSystem;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.Timer;
import java.util.TimerTask;
import net.minecraft.client.Minecraft;
import xyz.lpvproject.vapor.Client;
import xyz.lpvproject.vapor.comunication.packets.VpsboundPacket;
import xyz.lpvproject.vapor.comunication.packets.handler.PacketHandler;
import xyz.lpvproject.vapor.comunication.packets.vpsbound.SBCloseClientPacket;
import xyz.lpvproject.vapor.comunication.packets.vpsbound.SBKeepAlivePacket;
import xyz.lpvproject.vapor.comunication.screen.ComunicationGui;
import xyz.lpvproject.vapor.screens.LostConnectionScreen;
import xyz.lpvproject.vapor.system.LocalConfig;
import xyz.lpvproject.vapor.system.LogManager;
import xyz.lpvproject.vapor.system.enums.StaticScreen;

public class NettyClient extends Thread {
   static final LogManager.Logger logger = LogManager.getSystemLogger();
   static final int KEEP_ALIVE_DELAY = 1000;
   static volatile boolean shutdownThread = false;
   final byte[] key;
   final ComunicationGui gui;
   final Timer timer = new Timer();
   volatile boolean awaitingConnection = true;
   volatile boolean connected = false;
   volatile PacketHandler packetHandler;
   volatile long ping;

   public NettyClient(byte[] key) throws Exception {
      if (!shutdownThread) {
         Runtime.getRuntime().addShutdownHook(new Thread() {
            public void run() {
               if (Client.INSTANCE != null && Client.INSTANCE.getNettyClient() != null) {
                  Client.INSTANCE.getNettyClient().sendPacket(new SBCloseClientPacket());
               }

            }
         });
         shutdownThread = true;
      }

      this.key = key;
      this.gui = new ComunicationGui();
   }

   public void run() {
      Socket socket = null;

      try {
         socket = new Socket(LocalConfig.getServerHost(), LocalConfig.getServerPort());
         socket.setSoTimeout(10000);
         socket.setTcpNoDelay(true);
         DataInputStream input = new DataInputStream(socket.getInputStream());
         DataOutputStream output = new DataOutputStream(socket.getOutputStream());
         this.packetHandler = new PacketHandler(this.key, output);
         this.timer.scheduleAtFixedRate(new TimerTask() {
            public void run() {
               if (!NettyClient.this.packetHandler.writePacket(new SBKeepAlivePacket())) {
                  NettyClient.this.connectionLost();
                  NettyClient.this.timer.cancel();
               }

            }
         }, 0L, 1000L);
         this.awaitingConnection = false;
         this.connected = true;

         while(!socket.isClosed()) {
            this.packetHandler.readPacket(input).handle();
         }
      } catch (Throwable e) {
         e.printStackTrace();

         try {
            if (socket != null) {
               socket.close();
            }
         } catch (IOException ex) {
            ex.printStackTrace();
         }

         this.timer.cancel();
         this.connectionLost();
      } finally {
         this.awaitingConnection = false;
         this.connected = false;
      }

   }

   void connectionLost() {
      Minecraft mc = Minecraft.getInstance();
      if (!(mc.screen instanceof LostConnectionScreen)) {
         LostConnectionScreen lcs = (LostConnectionScreen)StaticScreen.LOST_CONNECTION_SCREEN.getScreen();
         lcs.reset();
         lcs.setLastScreen(mc.screen);
         RenderSystem.recordRenderCall(() -> mc.setScreen(lcs));
      }

   }

   public void sendPacket(VpsboundPacket packet) {
      if (this.packetHandler != null) {
         this.packetHandler.writePacket(packet);
      }
   }

   public void setConnectionPing(long ping) {
      this.ping = ping;
   }

   public long getConnectionPing() {
      return this.ping;
   }

   public PacketHandler getPacketHandler() {
      return this.packetHandler;
   }

   public ComunicationGui getGui() {
      return this.gui;
   }

   public boolean startWithFeedback() {
      this.start();

      while(this.awaitingConnection) {
         try {
            Thread.sleep(100L);
         } catch (InterruptedException ex) {
            ex.printStackTrace();
            return false;
         }
      }

      return this.connected;
   }
}
