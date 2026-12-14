package xyz.lpvproject.vapor.system.alt;

import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import xyz.lpvproject.vapor.Client;
import xyz.lpvproject.vapor.system.alt.microsoft.AuthorizationCodeHandler;

public abstract class GenericAccount {
   protected String name;
   protected String token;
   protected UUID uuid;
   protected boolean resolved;

   public boolean isResolved() {
      return this.resolved;
   }

   public abstract boolean isPremium();

   public abstract Type getType();

   public abstract boolean login();

   protected User user() {
      return Minecraft.getInstance().getUser();
   }

   protected void setSession(String name, String uuid, String token, User.Type type) {
      User user = Minecraft.getInstance().getUser();
      user.name = name;
      user.uuid = uuid;
      user.accessToken = token;
      user.type = type;
   }

   protected YggdrasilAuthenticationService authService() {
      return Minecraft.getInstance().authenticationService;
   }

   protected AuthorizationCodeHandler microsoftAuthCode() {
      return Client.INSTANCE.getAltManager().getMicrosoftAuthCodeHandler();
   }

   public String getName() {
      return this.name;
   }

   public static enum Type {
      CRACKED,
      MOJANG,
      MICROSOFT;
   }
}
