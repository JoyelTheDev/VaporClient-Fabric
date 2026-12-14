package xyz.lpvproject.vapor.system;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Properties;
import xyz.lpvproject.vapor.system.enums.PlanType;

public final class LocalConfig {
   public static final boolean OFFLINE = true;
   private static final File FILE = new File("config/vapor.properties");
   private static final Properties properties = new Properties();
   private static boolean loaded;

   private LocalConfig() {
   }

   private static synchronized void load() {
      if (!loaded) {
         loaded = true;
         if (FILE.isFile()) {
            try {
               InputStream in = new FileInputStream(FILE);

               try {
                  properties.load(in);
               } catch (Throwable var4) {
                  try {
                     in.close();
                  } catch (Throwable var3) {
                     var4.addSuppressed(var3);
                  }

                  throw var4;
               }

               in.close();
            } catch (IOException e) {
               e.printStackTrace();
            }
         }

         if (!properties.containsKey("plan")) {
            properties.setProperty("plan", PlanType.infinity.name());
         }

         if (!properties.containsKey("crasher.mcstructs.data")) {
            properties.setProperty("crasher.mcstructs.data", "{\"text\":\"#UUID#\",\"extra\":[#POWER#]}");
         }

         if (!properties.containsKey("server.host")) {
            properties.setProperty("server.host", "127.0.0.1");
         }

         if (!properties.containsKey("server.port")) {
            properties.setProperty("server.port", "6050");
         }

         if (!FILE.isFile()) {
            save();
         }

      }
   }

   public static PlanType getPlan() {
      String value = properties.getProperty("plan", PlanType.infinity.name());

      try {
         return PlanType.valueOf(value.trim().toLowerCase());
      } catch (IllegalArgumentException var2) {
         return PlanType.infinity;
      }
   }

   public static void setPlan(PlanType plan) {
      properties.setProperty("plan", plan.name());
      save();
   }

   public static String[] getProtectedCrasherData() {
      return new String[]{properties.getProperty("crasher.mcstructs.data", "")};
   }

   public static String getServerHost() {
      return properties.getProperty("server.host", "127.0.0.1");
   }

   public static int getServerPort() {
      try {
         return Integer.parseInt(properties.getProperty("server.port", "6050").trim());
      } catch (NumberFormatException var1) {
         return 6050;
      }
   }

   public static Properties getProperties() {
      return properties;
   }

   public static void save() {
      File parent = FILE.getParentFile();
      if (parent != null && !parent.isDirectory()) {
         parent.mkdirs();
      }

      try {
         OutputStream out = new FileOutputStream(FILE);

         try {
            properties.store(out, "VaporClient local settings");
         } catch (Throwable var5) {
            try {
               out.close();
            } catch (Throwable var4) {
               var5.addSuppressed(var4);
            }

            throw var5;
         }

         out.close();
      } catch (IOException e) {
         e.printStackTrace();
      }

   }

   static {
      load();
   }
}
