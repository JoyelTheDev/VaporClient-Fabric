package xyz.lpvproject.vapor.system;

import java.net.http.HttpClient;
import java.net.http.HttpResponse;
import java.net.http.HttpClient.Redirect;
import java.util.Map;
import xyz.lpvproject.vapor.system.connection.http.Request;
import xyz.lpvproject.vapor.system.connection.http.Response;

public class HttpManager {
   static final LogManager.Logger LOGGER = LogManager.getSystemLogger();
   static final HttpClient HTTP_CLIENT;

   public static <T> Response<T> sendRequest(Request request, HttpResponse.BodyHandler<T> handler) {
      return sendRequest(HTTP_CLIENT, request, handler);
   }

   public static void updateCookies(Map<String, String> cookies, Map<String, String> newCookies) {
      newCookies.forEach((k, v) -> cookies.put(k, v));
   }

   static <T> Response<T> sendRequest(HttpClient client, Request request, HttpResponse.BodyHandler<T> handler) {
      try {
         return Response.<T>adapt(client.send(request.get(), handler));
      } catch (Exception e) {
         LOGGER.error("Unable to send an HTTP request properly!", e);
         return null;
      }
   }

   static {
      HTTP_CLIENT = HttpClient.newBuilder().followRedirects(Redirect.NEVER).build();
   }
}
