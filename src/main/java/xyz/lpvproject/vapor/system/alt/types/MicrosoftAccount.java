package xyz.lpvproject.vapor.system.alt.types;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.exceptions.AuthenticationException;
import com.mojang.datafixers.util.Pair;
import java.util.Base64;
import net.minecraft.client.User;
import xyz.lpvproject.vapor.system.alt.GenericAccount;
import xyz.lpvproject.vapor.system.alt.microsoft.AuthorizationCodeHandler;

public class MicrosoftAccount extends GenericAccount {
   final String password;

   public MicrosoftAccount(String email, String password) {
      this.name = email;
      this.password = password;
      this.resolved = false;
   }

   public boolean isPremium() {
      return true;
   }

   public GenericAccount.Type getType() {
      return GenericAccount.Type.MICROSOFT;
   }

   public boolean login() {
      try {
         AuthorizationCodeHandler auth = this.microsoftAuthCode();
         String xboxAccessToken = auth.getAccessToken(this.name, this.password);
         JsonObject xsts = JsonParser.parseString(new String(Base64.getDecoder().decode(xboxAccessToken))).getAsJsonArray().get(1).getAsJsonObject().get("Item2").getAsJsonObject();
         Pair<JsonObject, String> object = auth.getUserFromXsts(xsts.get("DisplayClaims").getAsJsonObject().get("xui").getAsJsonArray().get(0).getAsJsonObject().get("uhs").getAsString(), xsts.get("Token").getAsString());
         JsonObject profile = (JsonObject)object.getFirst();
         if (!profile.has("id")) {
            throw new AuthenticationException("Got invalid MC profile!");
         } else {
            String name = profile.get("name").getAsString();
            String id = profile.get("id").getAsString();
            if (id.length() == 32) {
               String var10000 = id.substring(0, 8);
               id = var10000 + "-" + id.substring(8, 12) + "-" + id.substring(12, 16) + "-" + id.substring(16, 20) + "-" + id.substring(20);
            }

            this.name = name;
            this.resolved = true;
            this.setSession(name, id, (String)object.getSecond(), User.Type.MSA);
            return true;
         }
      } catch (Exception ex) {
         ex.printStackTrace();
         return false;
      }
   }
}
