package xyz.lpvproject.vapor.comunication.user;

import xyz.lpvproject.vapor.system.enums.PlanType;

public class VaporUser {
   final PlanType plan;
   final String name;

   public VaporUser(PlanType plan, String name) {
      this.plan = plan;
      this.name = name;
   }

   public PlanType getPlan() {
      return this.plan;
   }

   public String getName() {
      return this.name;
   }
}
