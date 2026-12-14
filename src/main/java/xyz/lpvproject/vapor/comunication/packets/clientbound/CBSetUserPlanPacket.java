package xyz.lpvproject.vapor.comunication.packets.clientbound;

import xyz.lpvproject.vapor.Client;
import xyz.lpvproject.vapor.comunication.packets.ClientboundPacket;
import xyz.lpvproject.vapor.comunication.packets.PacketBuf;
import xyz.lpvproject.vapor.system.enums.PlanType;

public class CBSetUserPlanPacket implements ClientboundPacket {
   PlanType plan;

   public void read(PacketBuf buf) throws Exception {
      this.plan = (PlanType)buf.readEnum(PlanType.class);
   }

   public void handle() {
      Client client = Client.INSTANCE;
      if (client.getPlanType() != null) {
         System.exit(0);
      } else {
         client.setPlanType(this.plan);
         this.getClient().setFeatureManager();
      }
   }
}
