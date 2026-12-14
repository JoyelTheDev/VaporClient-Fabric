package xyz.lpvproject.vapor.system.connection.http;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.time.Duration;
import java.util.Map;

public class Request {
   final HttpRequest.Builder builder;

   Request(URI uri, int timeout) throws Exception {
      this.builder = HttpRequest.newBuilder(uri).timeout(Duration.ofMillis((long)timeout));
   }

   public Request setMethod(Method method, String body) {
      this.builder.method(method.name(), body != null ? BodyPublishers.ofString(body) : BodyPublishers.noBody());
      return this;
   }

   public Request setCookies(Map<String, String> cookies) {
      StringBuilder sb = new StringBuilder();
      cookies.entrySet().forEach((c) -> sb.append(' ').append((String)c.getKey()).append('=').append((String)c.getValue()).append(';'));
      this.builder.header("cookie", sb.substring(0, sb.length() - 1));
      return this;
   }

   public Request setHeaders(String... headers) {
      this.builder.headers(headers);
      return this;
   }

   public HttpRequest get() {
      return this.builder.build();
   }

   public static Request prepare(URI uri, int timeout) {
      try {
         return new Request(uri, timeout);
      } catch (Exception ex) {
         ex.printStackTrace();
         return null;
      }
   }

   public static enum Method {
      GET,
      POST;

      // $FF: synthetic method
      private static Method[] $values() {
         return new Method[]{GET, POST};
      }
   }
}
