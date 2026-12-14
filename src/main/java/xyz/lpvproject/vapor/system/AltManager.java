package xyz.lpvproject.vapor.system;

import com.google.common.collect.Maps;
import java.util.Map;
import xyz.lpvproject.vapor.system.alt.GenericAccount;
import xyz.lpvproject.vapor.system.alt.microsoft.AuthorizationCodeHandler;

public class AltManager {
   final Map<String, GenericAccount> loadedProfiles = Maps.newLinkedHashMap();
   final AuthorizationCodeHandler microsoftHttpHandler = new AuthorizationCodeHandler();

   public Map<String, GenericAccount> getAlts() {
      return this.loadedProfiles;
   }

   public boolean addAlt(GenericAccount account) {
      return this.loadedProfiles.put(account.getName(), account) != null;
   }

   public boolean exists(String name) {
      return this.loadedProfiles.containsKey(name);
   }

   public AuthorizationCodeHandler getMicrosoftAuthCodeHandler() {
      return this.microsoftHttpHandler;
   }
}
