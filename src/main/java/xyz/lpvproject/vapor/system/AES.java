package xyz.lpvproject.vapor.system;

import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

public class AES {
   private static final String ALGORITHM = "AES";

   public static String encrypt(String data, String key) throws Exception {
      SecretKeySpec secretKey = getKey(key);
      Cipher cipher = Cipher.getInstance("AES");
      cipher.init(1, secretKey);
      byte[] encrypted = cipher.doFinal(data.getBytes("UTF-8"));
      return Base64.getEncoder().encodeToString(encrypted);
   }

   public static String decrypt(String encryptedData, String key) throws Exception {
      SecretKeySpec secretKey = getKey(key);
      Cipher cipher = Cipher.getInstance("AES");
      cipher.init(2, secretKey);
      byte[] decodedBytes = Base64.getDecoder().decode(encryptedData);
      byte[] original = cipher.doFinal(decodedBytes);
      return new String(original, "UTF-8");
   }

   private static SecretKeySpec getKey(String myKey) throws Exception {
      byte[] keyBytes = new byte[16];
      byte[] inputBytes = myKey.getBytes("UTF-8");
      int len = Math.min(inputBytes.length, keyBytes.length);
      System.arraycopy(inputBytes, 0, keyBytes, 0, len);
      return new SecretKeySpec(keyBytes, "AES");
   }
}
