package xyz.lpvproject.vapor.system.alt.types;

import net.minecraft.client.User;
import net.minecraft.core.UUIDUtil;
import xyz.lpvproject.vapor.system.alt.GenericAccount;

public class CrackedAccount extends GenericAccount {
   public CrackedAccount(String username) {
      this.name = username;
      this.uuid = UUIDUtil.createOfflinePlayerUUID(username);
      this.resolved = true;
   }

   public boolean isPremium() {
      return false;
   }

   public GenericAccount.Type getType() {
      return GenericAccount.Type.CRACKED;
   }

   public boolean login() {
      this.setSession(this.name, this.uuid.toString(), "", User.Type.MOJANG);
      return true;
   }
}
