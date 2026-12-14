package xyz.lpvproject.vapor.system.alt.types;

import com.mojang.authlib.Agent;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.UserAuthentication;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import net.minecraft.client.User;
import org.jetbrains.annotations.Nullable;
import xyz.lpvproject.vapor.system.alt.GenericAccount;

public class MojangAccount extends GenericAccount {
   boolean isUsername;
   @Nullable String email;
   String password;

   public MojangAccount(String userOrEmail, String password) {
      this.isUsername = !userOrEmail.contains("@");
      if (!this.isUsername) {
         this.email = userOrEmail;
      } else {
         this.name = userOrEmail;
      }

      this.password = password;
   }

   public boolean isPremium() {
      return true;
   }

   public GenericAccount.Type getType() {
      return GenericAccount.Type.MOJANG;
   }

   public boolean login() {
      YggdrasilAuthenticationService service = this.authService();
      UserAuthentication auth = service.createUserAuthentication(Agent.MINECRAFT);
      auth.setUsername(this.isUsername ? this.name : this.email);
      auth.setPassword(this.password);

      try {
         auth.logIn();
      } catch (Exception ex) {
         ex.printStackTrace();
         return false;
      }

      GameProfile profile = auth.getSelectedProfile();
      this.setSession(profile.getName(), profile.getId().toString(), auth.getAuthenticatedToken(), User.Type.MOJANG);
      return true;
   }
}
