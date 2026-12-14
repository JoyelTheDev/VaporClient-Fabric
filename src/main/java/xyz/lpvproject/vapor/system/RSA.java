package xyz.lpvproject.vapor.system;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Base64;
import javax.crypto.Cipher;

public class RSA {
   private KeyPair keyPair;

   public RSA() throws Exception {
      KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
      generator.initialize(2048);
      this.keyPair = generator.generateKeyPair();
   }

   public PublicKey getPublicKey() {
      return this.keyPair.getPublic();
   }

   public PrivateKey getPrivateKey() {
      return this.keyPair.getPrivate();
   }

   public static String encrypt(String message, PublicKey publicKey) throws Exception {
      Cipher cipher = Cipher.getInstance("RSA");
      cipher.init(1, publicKey);
      return Base64.getEncoder().encodeToString(cipher.doFinal(message.getBytes()));
   }

   public static String decrypt(String encrypted, PrivateKey privateKey) throws Exception {
      Cipher cipher = Cipher.getInstance("RSA");
      cipher.init(2, privateKey);
      return new String(cipher.doFinal(Base64.getDecoder().decode(encrypted)));
   }
}
