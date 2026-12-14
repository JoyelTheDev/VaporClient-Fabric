package xyz.lpvproject.vapor.system.connection.http;

import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.jetbrains.annotations.Nullable;

public class Response<T> {
   static final String COOKIES_HEADER = "Set-Cookie";
   final HttpResponse<T> response;

   Response(HttpResponse<T> response) {
      this.response = response;
   }

   public static <T> Response<T> adapt(HttpResponse<T> response) {
      return new Response<T>(response);
   }

   public boolean hasCookies() {
      return this.response.headers().map().containsKey("Set-Cookie");
   }

   public Map<String, String> getCookies(@Nullable Function<String, Boolean> filter) {
      return (Map)this.response.headers().allValues("Set-Cookie").stream().map((c) -> c.substring(0, c.indexOf(59))).filter((c) -> filter == null || (Boolean)filter.apply(c)).collect(Collectors.toMap((c) -> c.split("=")[0], (c) -> c.substring(c.indexOf(61) + 1)));
   }

   public T getBody() {
      return (T)this.response.body();
   }

   public Optional<String> getRedirectLink() {
      return this.getHeaderFirst("location");
   }

   public Response<T> previous() {
      return adapt((HttpResponse)this.response.previousResponse().get());
   }

   public int status() {
      return this.response.statusCode();
   }

   public Optional<String> getHeaderFirst(String key) {
      return this.response.headers().firstValue(key);
   }

   public List<String> getHeaderAll(String key) {
      return this.response.headers().allValues(key);
   }

   public Optional<String> searchBodyString(Pattern regex, int groupIndex) {
      Object body = this.response.body();
      if (!(body instanceof String bodyString)) {
         return Optional.empty();
      } else {
         Matcher matcher = regex.matcher(bodyString);
         return !matcher.find() ? Optional.empty() : Optional.of(matcher.group(groupIndex));
      }
   }
}
