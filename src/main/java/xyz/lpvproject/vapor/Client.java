package xyz.lpvproject.vapor;

import xyz.lpvproject.vapor.comunication.NettyClient;
import xyz.lpvproject.vapor.system.AltManager;
import xyz.lpvproject.vapor.system.CommandManager;
import xyz.lpvproject.vapor.system.DiscordAPI;
import xyz.lpvproject.vapor.system.EventManager;
import xyz.lpvproject.vapor.system.FeatureManager;
import xyz.lpvproject.vapor.system.LocalConfig;
import xyz.lpvproject.vapor.system.ProtocolManager;
import xyz.lpvproject.vapor.system.enums.PlanType;

public class Client {
   public static Client INSTANCE;
   static final String VERSION = "2.0";
   NettyClient nettyClient;
   FeatureManager moduleManager;
   EventManager eventManager;
   final ProtocolManager protocolManager;
   final AltManager altManager;
   final CommandManager commandManager;
   final byte[] key;
   volatile PlanType plan;

   public Client(byte[] key) {
      INSTANCE = this;
      this.key = key;
      if (!this.connect(false)) {
         System.exit(-1);
      }

      this.protocolManager = new ProtocolManager();
      this.altManager = new AltManager();
      this.commandManager = new CommandManager();
      new DiscordAPI();
   }

   public FeatureManager getFeatureManager() {
      return this.moduleManager;
   }

   public void setFeatureManager() {
      if (this.moduleManager == null) {
         this.moduleManager = new FeatureManager();
         this.eventManager = new EventManager();
      }
   }

   public EventManager getEventManager() {
      return this.eventManager;
   }

   public ProtocolManager getProtocolManager() {
      return this.protocolManager;
   }

   public void setPlanType(PlanType plan) {
      this.plan = plan;
   }

   public PlanType getPlanType() {
      return this.plan;
   }

   public NettyClient getNettyClient() {
      return this.nettyClient;
   }

   public boolean connect(boolean feedBack) {
      try {
         this.setPlanType(LocalConfig.getPlan());
         this.setFeatureManager();
         return true;
      } catch (Exception exception) {
         exception.printStackTrace();
         return false;
      }
   }

   public AltManager getAltManager() {
      return this.altManager;
   }

   public CommandManager getCommandManager() {
      return this.commandManager;
   }

   public static String getClientVersion() {
      return "2.0";
   }
}
