package xyz.lpvproject.vapor.system.enums;

import java.util.Arrays;
import java.util.List;
import xyz.lpvproject.vapor.commands.listener.CommandListener;
import xyz.lpvproject.vapor.features.Feature;
import xyz.lpvproject.vapor.features.combat.Disabler;
import xyz.lpvproject.vapor.features.combat.Killaura;
import xyz.lpvproject.vapor.features.combat.Velocity;
import xyz.lpvproject.vapor.features.exploit.advanced.AdvancedBookCrasher;
import xyz.lpvproject.vapor.features.exploit.advanced.FaweModernCrasher;
import xyz.lpvproject.vapor.features.exploit.advanced.FireworkCrasher;
import xyz.lpvproject.vapor.features.exploit.advanced.HypixelCrasher;
import xyz.lpvproject.vapor.features.exploit.advanced.ViaRewindSoftCrasher;
import xyz.lpvproject.vapor.features.exploit.basic.BasicBookCrasher;
import xyz.lpvproject.vapor.features.exploit.basic.BasicExceptioner;
import xyz.lpvproject.vapor.features.exploit.basic.BasicPluginCrasher;
import xyz.lpvproject.vapor.features.exploit.basic.BasicSkullCrasher;
import xyz.lpvproject.vapor.features.exploit.basic.ChunkLoadCrasher;
import xyz.lpvproject.vapor.features.exploit.basic.EntityCrasher;
import xyz.lpvproject.vapor.features.exploit.basic.ExploitFixerCrasher;
import xyz.lpvproject.vapor.features.exploit.basic.KnowledgeBookCrasher;
import xyz.lpvproject.vapor.features.exploit.basic.ModernCrasher;
import xyz.lpvproject.vapor.features.exploit.basic.SignExploit;
import xyz.lpvproject.vapor.features.exploit.elite.MCStructsCrasher;
import xyz.lpvproject.vapor.features.helper.exploit.ChatFilter;
import xyz.lpvproject.vapor.features.helper.exploit.CustomChannelListener;
import xyz.lpvproject.vapor.features.helper.exploit.DisconnectionKillSwitch;
import xyz.lpvproject.vapor.features.helper.exploit.ForgeSpoofFilter;
import xyz.lpvproject.vapor.features.helper.exploit.LagDetectionHelper;
import xyz.lpvproject.vapor.features.helper.exploit.VanishRadar;
import xyz.lpvproject.vapor.features.move.Flight;
import xyz.lpvproject.vapor.features.move.NoFall;
import xyz.lpvproject.vapor.features.move.Speed;
import xyz.lpvproject.vapor.features.move.Sprint;
import xyz.lpvproject.vapor.features.render.DiscordRCP;
import xyz.lpvproject.vapor.features.render.FClickGUI;
import xyz.lpvproject.vapor.features.render.FHud;
import xyz.lpvproject.vapor.features.render.FreeCam;
import xyz.lpvproject.vapor.features.settings.Setting;

public enum PlanType {
   starter(new Feature[]{new Disabler(), new Killaura(), new Velocity(), new FClickGUI(), new Flight(), new NoFall(), new Speed(), new Sprint(), new FreeCam(), new FHud(), new DiscordRCP(), new LagDetectionHelper(), new CustomChannelListener(), new CommandListener(), new DisconnectionKillSwitch(), new ChatFilter(), new VanishRadar()}),
   basic(new Feature[]{new BasicBookCrasher(), new SignExploit(), new EntityCrasher(), new ModernCrasher(), new ExploitFixerCrasher(), new BasicPluginCrasher(), new BasicSkullCrasher(), new BasicExceptioner(), new ChunkLoadCrasher(), new KnowledgeBookCrasher()}),
   advanced(new Feature[]{new ForgeSpoofFilter(), new HypixelCrasher(), new AdvancedBookCrasher(), new FaweModernCrasher(), new FireworkCrasher(), new ViaRewindSoftCrasher()}),
   elite(new Feature[]{new MCStructsCrasher()}),
   infinity(new Feature[0]);

   final Feature[] planFeatures;

   private PlanType(Feature... features) {
      this.planFeatures = features;

      for(Feature feature : features) {
         List<Setting<?>> settings = feature.getSettings();
         Arrays.stream(feature.getClass().getDeclaredFields()).filter((field) -> field.getType().getSuperclass() == Setting.class).forEach((field) -> {
            try {
               settings.add((Setting)field.get(feature));
            } catch (Exception ex) {
               ex.printStackTrace();
            }

         });
      }

   }

   public Feature[] getPlanFeatures() {
      return this.planFeatures;
   }

   // $FF: synthetic method
   private static PlanType[] $values() {
      return new PlanType[]{starter, basic, advanced, elite, infinity};
   }
}
