package xyz.lpvproject.vapor.features.helper;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.checkerframework.checker.nullness.qual.Nullable;
import xyz.lpvproject.vapor.system.HttpManager;
import xyz.lpvproject.vapor.system.LogManager;
import xyz.lpvproject.vapor.system.connection.http.Request;
import xyz.lpvproject.vapor.system.connection.http.Response;

public class UUIDHelper {
   public static String retrieveUUIDFromName(String name, boolean fixed) {
      try {
         return (String)CompletableFuture.supplyAsync(() -> {
            Response<String> response = HttpManager.<String>sendRequest(Request.prepare(URI.create("https://api.mojang.com/users/profiles/minecraft/" + name), 5000), BodyHandlers.ofString(StandardCharsets.UTF_8));
            response.status();
            JsonElement element = JsonParser.parseString(response.getBody());
            JsonObject object = element.getAsJsonObject();
            String uuid = object.get("id").getAsString();
            return fixed ? fixUUID(uuid) : uuid;
         }).get(2000L, TimeUnit.MILLISECONDS);
      } catch (TimeoutException var3) {
         LogManager.printChat("Unable to contact api! (Timed out)", true);
         return null;
      } catch (Exception ex) {
         ex.printStackTrace();
         return null;
      }
   }

   public static String fixUUID(String uuid) {
      StringBuilder sb = new StringBuilder(uuid);
      sb.insert(8, '-');
      sb.insert(13, '-');
      sb.insert(18, '-');
      sb.insert(23, '-');
      return sb.toString();
   }

   public static @Nullable UUID parseUUID(String uuidString) {
      try {
         return UUID.fromString(uuidString);
      } catch (IllegalArgumentException var2) {
         return null;
      }
   }
}
