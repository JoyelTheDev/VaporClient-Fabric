package xyz.lpvproject.vapor.system.alt.microsoft;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.exceptions.AuthenticationException;
import com.mojang.datafixers.util.Pair;
import io.netty.util.internal.ThreadLocalRandom;
import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import xyz.lpvproject.vapor.system.HttpManager;
import xyz.lpvproject.vapor.system.connection.http.Request;
import xyz.lpvproject.vapor.system.connection.http.Response;

public class AuthorizationCodeHandler {
   static final URI MS_REDIRECT_OAUTH_URL = URI.create("https://sisu.xboxlive.com/connect/XboxLive/?state=login&cobrandId=8058f65d-ce06-4c30-9559-473c9275a65d&tid=896928775&ru=https%3A%2F%2Fwww.minecraft.net%2Fen-us%2Flogin&aid=1142970254");
   static final URI MC_AUTH_URL = URI.create("https://api.minecraftservices.com/authentication/login_with_xbox");
   static final URI MC_PROFILE_URL = URI.create("https://api.minecraftservices.com/minecraft/profile");
   static final String[] MS_CREDENTIAL_FIELDS = new String[]{"username", "uaid", "isOtherIdpSupported", "checkPhones", "isRemoteNGCSupported", "isCookieBannerShown", "isFidoSupported", "forceotclogin", "otclogindisallowed", "isExternalFederationDisallowed", "isRemoteConnectSupported", "federationFlags", "isSignup", "flowToken"};
   static final String[] MS_DATA_FIELDS = new String[]{"i13", "login", "loginfmt", "type", "LoginOptions", "lrt", "lrtPartition", "hisRegion", "hisScaleUnit", "passwd", "ps", "psRNGCDefaultType", "psRNGCEntropy", "psRNGCSLK", "canary", "ctx", "hpgrequestid", "PPFT", "PPSX", "NewUser", "FoundMSAs", "fspost", "i21", "CookieDisclosure", "IsFidoSupported", "isSignupPost", "isRecoveryAttemptPost", "i19"};
   static final String[] MS_AUTHORIZATION_FIELDS = new String[]{"LoginOptions", "type", "ctx", "hpgrequestid", "PPFT", "i19"};
   static final Pattern MS_PPFT_PATTERN = Pattern.compile("PPFT\".*?value=\"(.*?)\"");
   static final Pattern MS_CREDENTIALS_PATTERN = Pattern.compile("'((https://login.live.com/GetCredentialType.srf).*?)'");
   static final Pattern MS_POST_CREDENTIALS_PATTERN = Pattern.compile("urlPostMsa:'(.*?)'");
   static final Pattern MS_POST_LOGIN_PATTERN = Pattern.compile("urlPost:'(.*?)'");
   static final Pattern MS_SFT_PATTERN = Pattern.compile("sFT:'(.*?)'");
   static final Pattern MS_ACCESS_TOKEN_PATTERN = Pattern.compile("accessToken=(.*?)(&|$)");

   public String getAccessToken(String email, String password) throws AuthenticationException, UnsupportedEncodingException {
      Response<String> firstRedirect = HttpManager.<String>sendRequest(Request.prepare(MS_REDIRECT_OAUTH_URL, 5000).setMethod(Request.Method.GET, (String)null), BodyHandlers.ofString(StandardCharsets.UTF_8));
      Optional<String> oauthRedirect = firstRedirect.getRedirectLink();
      if (!oauthRedirect.isPresent()) {
         throw new AuthenticationException("Client was not redirected to oAuth page!");
      } else {
         Response<String> oauthResponse = HttpManager.<String>sendRequest(Request.prepare(URI.create(((String)oauthRedirect.get()).replace(" ", "%20")), 5000).setMethod(Request.Method.GET, (String)null), BodyHandlers.ofString(StandardCharsets.UTF_8));
         Map<String, String> cookies = oauthResponse.getCookies((Function)null);
         Optional<String> optionalPPFT = oauthResponse.searchBodyString(MS_PPFT_PATTERN, 1);
         if (!optionalPPFT.isPresent()) {
            throw new AuthenticationException("Failed to find a PPFT token!");
         } else {
            String ppft = (String)optionalPPFT.get();
            Optional<String> optionalCredentials = oauthResponse.searchBodyString(MS_CREDENTIALS_PATTERN, 1);
            if (!optionalCredentials.isPresent()) {
               throw new AuthenticationException("Failed to find the credentials url!");
            } else {
               Response<String> credentialsResponse = HttpManager.<String>sendRequest(Request.prepare(URI.create((String)optionalCredentials.get()), 5000).setMethod(Request.Method.POST, this.getCredentialTypeJson(email, ppft, (String)cookies.get("uaid"))).setHeaders("accept", "application/json", "content-type", "application/json; charset=UTF-8").setCookies(cookies), BodyHandlers.ofString(StandardCharsets.UTF_8));
               HttpManager.updateCookies(cookies, credentialsResponse.getCookies((s) -> s.length() > 10));
               Optional<String> optionalLogin = oauthResponse.searchBodyString(MS_POST_CREDENTIALS_PATTERN, 1);
               if (!optionalLogin.isPresent()) {
                  throw new AuthenticationException("Failed to find the login url!");
               } else {
                  Response<String> loginResponse = HttpManager.<String>sendRequest(Request.prepare(URI.create((String)optionalLogin.get()), 5000).setMethod(Request.Method.POST, this.getURLEncodedData(email, password, ppft)).setHeaders("content-type", "application/x-www-form-urlencoded").setCookies(cookies), BodyHandlers.ofString(StandardCharsets.UTF_8));
                  Optional<String> optionalPostLogin = loginResponse.searchBodyString(MS_POST_LOGIN_PATTERN, 1);
                  if (!optionalPostLogin.isPresent()) {
                     throw new AuthenticationException("Failed to find the login response url!");
                  } else {
                     HttpManager.updateCookies(cookies, loginResponse.getCookies((c) -> c.startsWith("__Host-MSAAUTH") && c.length() > 25 || c.startsWith("OParams") || c.startsWith("MSPOK") && c.length() > 50));
                     Optional<String> sft = loginResponse.searchBodyString(MS_SFT_PATTERN, 1);
                     if (!sft.isPresent()) {
                        throw new AuthenticationException("SFT not found!");
                     } else {
                        Response<String> refreshResponse = HttpManager.<String>sendRequest(Request.prepare(URI.create((String)optionalPostLogin.get()), 5000).setMethod(Request.Method.POST, this.getAuthorizationData((String)sft.get())).setHeaders("content-type", "application/x-www-form-urlencoded").setCookies(cookies), BodyHandlers.ofString(StandardCharsets.UTF_8));
                        Optional<String> refreshLink = refreshResponse.getRedirectLink();
                        if (!refreshLink.isPresent()) {
                           throw new AuthenticationException("No refresh link was not present!");
                        } else {
                           Response<String> accessResponse = HttpManager.<String>sendRequest(Request.prepare(URI.create((String)refreshLink.get()), 5000).setMethod(Request.Method.GET, (String)null), BodyHandlers.ofString(StandardCharsets.UTF_8));
                           Optional<String> accessLink = accessResponse.getRedirectLink();
                           if (!accessLink.isPresent()) {
                              throw new AuthenticationException("No access link was present!");
                           } else {
                              Matcher accessMatcher = MS_ACCESS_TOKEN_PATTERN.matcher((CharSequence)accessLink.get());
                              if (!accessMatcher.find()) {
                                 throw new AuthenticationException("Didn't redirect to access token!");
                              } else {
                                 return "";
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public Pair<JsonObject, String> getUserFromXsts(String xstsId, String xstsToken) throws AuthenticationException {
      Response<String> xstsResponse = HttpManager.<String>sendRequest(Request.prepare(MC_AUTH_URL, 5000).setMethod(Request.Method.POST, "{\"identityToken\":\"XBL3.0 x=" + xstsId + ";" + xstsToken + "\",\"ensureLegacyEnabled\":true}").setHeaders("accept", "application/json", "content-type", "application/json"), BodyHandlers.ofString(StandardCharsets.UTF_8));
      throwIfInvalid(xstsResponse, "Failed to get minecraft session token!");
      String session_token = JsonParser.parseString(xstsResponse.getBody()).getAsJsonObject().get("access_token").getAsString();
      Response<String> profileResponse = HttpManager.<String>sendRequest(Request.prepare(MC_PROFILE_URL, 5000).setMethod(Request.Method.GET, (String)null).setHeaders("Authorization", "Bearer " + session_token), BodyHandlers.ofString(StandardCharsets.UTF_8));
      System.out.println(session_token);
      throwIfInvalid(profileResponse, "Failed to get minecraft profile!");
      return Pair.of(JsonParser.parseString(profileResponse.getBody()).getAsJsonObject(), session_token);
   }

   String getCredentialTypeJson(String email, String ppft, String uaid) {
      JsonObject object = new JsonObject();

      for(String name : MS_CREDENTIAL_FIELDS) {
         byte var11 = -1;
         switch (name.hashCode()) {
            case -1530015067:
               if (name.equals("otclogindisallowed")) {
                  var11 = 5;
               }
               break;
            case -1510255253:
               if (name.equals("flowToken")) {
                  var11 = 13;
               }
               break;
            case -1423714252:
               if (name.equals("isRemoteNGCSupported")) {
                  var11 = 10;
               }
               break;
            case -1092840393:
               if (name.equals("isCookieBannerShown")) {
                  var11 = 3;
               }
               break;
            case -1073876716:
               if (name.equals("isRemoteConnectSupported")) {
                  var11 = 7;
               }
               break;
            case -265713450:
               if (name.equals("username")) {
                  var11 = 0;
               }
               break;
            case -228433182:
               if (name.equals("isSignup")) {
                  var11 = 8;
               }
               break;
            case 3582119:
               if (name.equals("uaid")) {
                  var11 = 1;
               }
               break;
            case 671570925:
               if (name.equals("checkPhones")) {
                  var11 = 9;
               }
               break;
            case 911024050:
               if (name.equals("isExternalFederationDisallowed")) {
                  var11 = 6;
               }
               break;
            case 1019385526:
               if (name.equals("isFidoSupported")) {
                  var11 = 11;
               }
               break;
            case 1213120671:
               if (name.equals("isOtherIdpSupported")) {
                  var11 = 2;
               }
               break;
            case 1434743542:
               if (name.equals("forceotclogin")) {
                  var11 = 4;
               }
               break;
            case 1976604932:
               if (name.equals("federationFlags")) {
                  var11 = 12;
               }
         }

         String value;
         switch (name) {
            case "username":
               value = email;
               break;
            case "uaid":
               value = uaid;
               break;
            case "isOtherIdpSupported":
            case "isCookieBannerShown":
            case "forceotclogin":
            case "otclogindisallowed":
            case "isExternalFederationDisallowed":
            case "isRemoteConnectSupported":
            case "isSignup":
               object.addProperty(name, false);
               continue;
            case "checkPhones":
            case "isRemoteNGCSupported":
            case "isFidoSupported":
               object.addProperty(name, true);
               continue;
            case "federationFlags":
               object.addProperty(name, 3);
               continue;
            case "flowToken":
               value = ppft;
               break;
            default:
               value = null;
         }

         object.addProperty(name, value);
      }

      return object.toString();
   }

   String getURLEncodedData(String email, String password, String ppft) {
      StringBuilder sb = new StringBuilder();

      for(String field : MS_DATA_FIELDS) {
         if (field.equals("i13")) {
            sb.append("i13=0");
         } else {
            String value = "";
            switch (field) {
               case "lrt":
               case "lrtPartition":
               case "hisRegion":
               case "hisScaleUnit":
               case "psRNGCDefaultType":
               case "psRNGCEntropy":
               case "psRNGCSLK":
               case "canary":
               case "ctx":
               case "hpgrequestid":
               case "FoundMSAs":
               default:
                  break;
               case "LoginOptions":
                  value = "3";
                  break;
               case "NewUser":
               case "IsFidoSupported":
                  value = "1";
                  break;
               case "login":
               case "loginfmt":
                  value = email;
                  break;
               case "type":
                  value = "11";
                  break;
               case "passwd":
                  value = password;
                  break;
               case "ps":
                  value = "2";
                  break;
               case "PPFT":
                  value = ppft;
                  break;
               case "PPSX":
                  value = "Passpor";
                  break;
               case "fspost":
               case "i21":
               case "CookieDisclosure":
               case "isSignupPost":
               case "isRecoveryAttemptPost":
                  value = "0";
                  break;
               case "i19":
                  value = String.valueOf(ThreadLocalRandom.current().nextInt(0, 1000000));
            }

            if (!value.isEmpty()) {
               value = URLEncoder.encode(value, StandardCharsets.UTF_8);
            }

            sb.append("&").append(field).append("=").append(value);
         }
      }

      return sb.toString();
   }

   String getAuthorizationData(String ppft) {
      StringBuilder sb = new StringBuilder();

      for(String field : MS_AUTHORIZATION_FIELDS) {
         if (field.equals("LoginOptions")) {
            sb.append("LoginOptions=3");
         } else {
            String value = "";
            switch (field) {
               case "ctx":
               case "hpgrequestid":
               default:
                  break;
               case "type":
                  value = "28";
                  break;
               case "PPFT":
                  value = ppft;
                  break;
               case "i19":
                  value = String.valueOf(ThreadLocalRandom.current().nextInt(0, 1000000));
            }

            if (!value.isEmpty()) {
               value = URLEncoder.encode(value, StandardCharsets.UTF_8);
            }

            sb.append('&').append(field).append('=').append(value);
         }
      }

      return sb.toString();
   }

   static void throwIfInvalid(Response<?> response, String reason) throws AuthenticationException {
      int status = response.status();
      if (response == null || status < 200 || status >= 300) {
         throw new AuthenticationException(reason);
      }
   }
}
