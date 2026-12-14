package xyz.lpvproject.vapor.system;

import com.google.common.collect.Lists;
import java.lang.StackWalker.Option;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.logging.LogRecord;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.apache.logging.log4j.Level;

public class LogManager {
   static final String PREFIX = "§cVapor §8» §7";
   static Logger LOGGER = new Logger() {
      public boolean isEnabled() {
         return true;
      }
   };

   public static void silence() {
      LOGGER = new Logger() {
         public boolean isEnabled() {
            return false;
         }
      };
   }

   public static Logger getSystemLogger() {
      return LOGGER;
   }

   public static void printChat(String message, boolean prefix) {
      if (prefix) {
         message = "§cVapor §8» §7" + message;
      }

      Minecraft.getInstance().getChatListener().handleSystemMessage(Component.literal(message), false);
   }

   public interface Logger {
      DateFormat timestamp = new SimpleDateFormat("HH:mm:ss");
      StackWalker stackWalker = StackWalker.getInstance(Option.RETAIN_CLASS_REFERENCE);

      boolean isEnabled();

      default boolean isDebugEnabled() {
         return false;
      }

      default void info(String message, Object... formats) {
         this.log(Level.INFO, message, stackWalker.getCallerClass(), formats);
      }

      default void debug(String message, Object... formats) {
         if (this.isDebugEnabled()) {
            this.log(Level.DEBUG, message, stackWalker.getCallerClass(), formats);
         }
      }

      default void error(String message, Object... formats) {
         this.log(Level.ERROR, message, stackWalker.getCallerClass(), formats);
      }

      default void warn(String message, Object... formats) {
         this.log(Level.WARN, message, stackWalker.getCallerClass(), formats);
      }

      default void fatal(String message, Object... formats) {
         this.log(Level.FATAL, message, stackWalker.getCallerClass(), formats);
      }

      default void log(Level level, String message, Class<?> callerClazz, Object... formats) {
         if (this.isEnabled()) {
            List<Object> formatting = Lists.newArrayList();
            List<Throwable> throwables = Lists.newArrayList();

            for(Object obj : formats) {
               if (obj instanceof Throwable) {
                  throwables.add((Throwable)obj);
               } else {
                  formatting.add(obj);
               }
            }

            System.out.println(String.format("[%s] (%s) [%s] - %s", timestamp.format(new Date()), level.name(), callerClazz.getSimpleName(), formatting.isEmpty() ? message : String.format(message.replace("{}", "%s"), formatting.toArray())));
            if (!throwables.isEmpty()) {
               for(Throwable thr : throwables) {
                  thr.printStackTrace();
               }
            }

         }
      }
   }

   public static class AdaptedJLogger extends java.util.logging.Logger implements Logger {
      final Logger base = LogManager.getSystemLogger();

      public AdaptedJLogger() {
         super("logger", (String)null);
      }

      public boolean isEnabled() {
         return this.base.isEnabled();
      }

      public void log(LogRecord record) {
         this.log(record.getLevel(), record.getMessage(), 0, 0);
      }

      public void log(java.util.logging.Level level, String msg, int k, int t, Object... formats) {
         if (level == java.util.logging.Level.FINE) {
            this.base.debug(msg, formats);
         } else if (level == java.util.logging.Level.WARNING) {
            this.base.warn(msg, formats);
         } else if (level == java.util.logging.Level.SEVERE) {
            this.base.error(msg, formats);
         } else if (level == java.util.logging.Level.INFO) {
            this.base.info(msg, formats);
         } else {
            this.base.info(msg, formats);
         }

      }

      public void log(java.util.logging.Level level, String msg, Object[] formats) {
         this.log(level, msg, 0, 0, formats);
      }

      public void log(java.util.logging.Level level, String msg, Throwable throwable) {
         this.log(level, msg, 0, 0, throwable);
      }

      public void log(java.util.logging.Level level, String msg, Object format) {
         this.log(level, msg, 0, 0, format);
      }
   }
}
