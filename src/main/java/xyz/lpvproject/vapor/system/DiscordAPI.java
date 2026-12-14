package xyz.lpvproject.vapor.system;

import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import net.arikia.dev.drpc.DiscordEventHandlers;
import net.arikia.dev.drpc.DiscordRPC;
import net.arikia.dev.drpc.DiscordRichPresence;
import xyz.lpvproject.vapor.Client;
import xyz.lpvproject.vapor.features.render.DiscordRCP;

public class DiscordAPI {
   private final DiscordRichPresence richPresence = (new DiscordRichPresence.Builder("Loading VaporClient...")).setBigImage("logo", "VaporClient").setStartTimestamps(System.currentTimeMillis()).build();
   private boolean enabled = true;

   public DiscordAPI() {
      this.init();
      this.startTask();
      DiscordRPC.discordUpdatePresence(this.richPresence);
   }

   private void init() {
      DiscordEventHandlers handlers = (new DiscordEventHandlers.Builder()).setReadyEventHandler((user) -> System.out.printf("Connected to %s#%s (%s)%n", user.username, user.discriminator, user.userId)).build();
      DiscordRPC.discordInitialize("1314872727743762473", handlers, true);
   }

   private void startTask() {
      Executors.newSingleThreadScheduledExecutor().scheduleWithFixedDelay(() -> {
         boolean isFeatureEnabled = ((DiscordRCP)Client.INSTANCE.getFeatureManager().getFeature(DiscordRCP.class)).isEnabled();
         if (isFeatureEnabled) {
            if (!this.enabled) {
               this.init();
               this.enabled = true;
            }

            this.richPresence.details = "Minecraft Exploit Client";
            this.richPresence.state = "Local build";
            DiscordRPC.discordUpdatePresence(this.richPresence);
         } else if (this.enabled) {
            DiscordRPC.discordShutdown();
            this.enabled = false;
         }

      }, 5L, 5L, TimeUnit.SECONDS);
   }
}
