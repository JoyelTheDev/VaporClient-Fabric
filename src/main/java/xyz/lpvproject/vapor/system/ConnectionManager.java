package xyz.lpvproject.vapor.system;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.Socket;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import org.apache.commons.lang3.RandomStringUtils;

public class ConnectionManager {
   public static void connect() throws Exception {
      Socket socket = new Socket("localhost", 4050);
      DataInputStream in = new DataInputStream(socket.getInputStream());
      DataOutputStream out = new DataOutputStream(socket.getOutputStream());
      int length = in.readInt();
      byte[] pubBytes = new byte[length];
      in.readFully(pubBytes);
      KeyFactory keyFactory = KeyFactory.getInstance("RSA");
      X509EncodedKeySpec pubKeySpec = new X509EncodedKeySpec(pubBytes);
      PublicKey pubKey = keyFactory.generatePublic(pubKeySpec);
      String AESKey = RandomStringUtils.random(16);
      String keyShare = RSA.encrypt(AESKey, pubKey);
      out.writeUTF(keyShare);
      out.flush();
      if (!AES.decrypt(in.readUTF(), AESKey).equals("CONNECTED")) {
         System.exit(670);
      }

      String message = "LOGIN hwid";
      out.writeUTF(AES.encrypt(message, AESKey));
      out.flush();
      String response = AES.decrypt(in.readUTF(), AESKey);
      if (response.equals("ERROR") || response.equals("UNKNOWN_COMMAND")) {
         socket.close();
         System.exit(756);
      }
   }

   public static void main(String[] args) throws Exception {
      connect();
   }
}
