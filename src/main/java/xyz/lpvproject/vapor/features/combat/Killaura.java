package xyz.lpvproject.vapor.features.combat;

import com.mojang.datafixers.util.Pair;
import io.netty.util.internal.ThreadLocalRandom;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import xyz.lpvproject.vapor.features.Feature;
import xyz.lpvproject.vapor.features.helper.LookHelper;
import xyz.lpvproject.vapor.features.settings.type.BooleanSetting;
import xyz.lpvproject.vapor.features.settings.type.ModeSetting;
import xyz.lpvproject.vapor.features.settings.type.SliderSetting;
import xyz.lpvproject.vapor.system.enums.EventType;
import xyz.lpvproject.vapor.system.event.VaporEvent;
import xyz.lpvproject.vapor.system.event.impl.KillauraEvent;
import xyz.lpvproject.vapor.system.event.impl.MotionEventPost;
import xyz.lpvproject.vapor.system.event.impl.MotionEventPre;
import xyz.lpvproject.vapor.system.math.Vector2f;

public class Killaura extends Feature {
   public final ModeSetting triggerType = new ModeSetting("Target", new String[]{"Single", "Switch", "Multi"}, (Pair)null);
   public final SliderSetting switchCooldown;
   public final ModeSetting orderType;
   public final ModeSetting rotationsType;
   public final SliderSetting angleLimit;
   public final BooleanSetting sensitivity;
   public final BooleanSetting raytrace;
   public final ModeSetting autoblockType;
   public final ModeSetting sortType;
   public final SliderSetting reach;
   public final SliderSetting cps;
   public final BooleanSetting noSwing;
   public final BooleanSetting players;
   public final BooleanSetting mobs;
   public final BooleanSetting animals;
   public final BooleanSetting invisibles;
   public float[] rotations;
   int switchTicks;
   int cpsCap;
   public LivingEntity currentTarget;
   public LivingEntity lastTarget;

   public Killaura() {
      super("Killaura", "Automatically hits living entities", Feature.Category.COMBAT, true);
      this.switchCooldown = new SliderSetting("Switch cooldown", 1, 1, 6, 1, this.triggerType, false, new String[]{"Switch"});
      this.orderType = new ModeSetting("Packet order", new String[]{"Pre", "Post"}, (Pair)null);
      this.rotationsType = new ModeSetting("Rotations", new String[]{"None", "Basic"}, (Pair)null);
      this.angleLimit = new SliderSetting("Limit angle", 90, 5, 180, 1, this.rotationsType, false, new String[]{"Basic"});
      this.sensitivity = new BooleanSetting("GCD fix", false, this.rotationsType, false, new String[]{"Basic"});
      this.raytrace = new BooleanSetting("Raytrace", false, (Pair)null);
      this.autoblockType = new ModeSetting("Autoblock", new String[]{"None", "Vanilla"}, (Pair)null);
      this.sortType = new ModeSetting("Targets sorting", new String[]{"Distance", "Health"}, (Pair)null);
      this.reach = new SliderSetting("Reach", (double)4.0F, (double)3.0F, (double)6.0F, 0.1, (Pair)null);
      this.cps = new SliderSetting("Cps", (double)10.0F, (double)8.0F, (double)20.0F, 0.1, (Pair)null);
      this.noSwing = new BooleanSetting("Silent animation", false, (Pair)null);
      this.players = new BooleanSetting("Hit players", true, (Pair)null);
      this.mobs = new BooleanSetting("Hit mobs", false, (Pair)null);
      this.animals = new BooleanSetting("Hit animals", false, (Pair)null);
      this.invisibles = new BooleanSetting("Hit invisibles", true, (Pair)null);
   }

   protected void onEnable() {
      this.cpsCap = this.cps.getMax().intValue();
      this.switchTicks = 0;
      this.currentTarget = this.lastTarget = null;
      this.rotations = null;
   }

   protected void onDisable() {
   }

   public void onEvent(VaporEvent event) {
      String order = this.orderType.get();
      EventType type = event.type;
      switch (type) {
         default:
            if (type == (order.equals("Pre") ? EventType.MOTION_PRE : EventType.MOTION_POST)) {
               Minecraft mc = this.mc();
               LocalPlayer player = mc.player;
               Vec3 var10000;
               switch (type) {
                  case MOTION_PRE -> var10000 = ((MotionEventPre)event).getPos();
                  case MOTION_POST -> var10000 = ((MotionEventPost)event).getLastPos();
                  default -> var10000 = null;
               }

               Vec3 position = var10000;
               double x = position.x;
               double y = position.y;
               double z = position.z;
               ++this.cpsCap;
               float distance = this.reach.get().floatValue();
               float distance2 = distance + 1.0F;
               Stream var28 = mc.level.getEntitiesOfClass(LivingEntity.class, new AABB(x - (double)distance2, y - (double)distance2, z - (double)distance2, x + (double)distance2, y + (double)distance2, z + (double)distance2)).stream().filter((targetx) -> {
                  if (targetx instanceof LocalPlayer) {
                     return false;
                  } else if (targetx.isDeadOrDying()) {
                     return false;
                  } else if (position.distanceTo(targetx.position()) > (double)distance) {
                     return false;
                  } else if (targetx.isInvisible() && !this.invisibles.get()) {
                     return false;
                  } else if (targetx.getType() == EntityType.PLAYER && !this.players.get()) {
                     return false;
                  } else if (targetx instanceof Enemy && !this.mobs.get()) {
                     return false;
                  } else {
                     return !(targetx instanceof Animal) || this.animals.get();
                  }
               });
               Object var10001;
               switch (this.sortType.get()) {
                  case "Distance" -> var10001 = new DistanceComparator(position);
                  case "Health" -> var10001 = new HealthComparator();
                  default -> var10001 = null;
               }

               List<LivingEntity> targets = (List)var28.sorted((Comparator)var10001).collect(Collectors.toList());
               Vector2f var29;
               switch (type) {
                  case MOTION_PRE -> var29 = ((MotionEventPre)event).getLook();
                  case MOTION_POST -> var29 = ((MotionEventPost)event).getLastLook();
                  default -> var29 = null;
               }

               Vector2f look = var29;
               if (targets.isEmpty()) {
                  if (this.rotations != null) {
                     this.rotations = LookHelper.limitAngleChange(this.rotations, new float[]{look.getPitch(), look.getYaw()}, this.angleLimit.get().floatValue());
                     look.setPitch(this.rotations[0]);
                     look.setYaw(this.rotations[1]);
                  }

                  this.currentTarget = null;
               } else {
                  String trigger = this.triggerType.get();
                  LivingEntity first = (LivingEntity)targets.get(0);
                  LivingEntity target = null;
                  switch (this.autoblockType.get()) {
                     case "None":
                     default:
                        boolean hasRots = !this.rotationsType.get().equals("None");
                        switch (trigger) {
                           case "Single":
                              target = this.lastTarget != null && targets.contains(this.lastTarget) ? (this.currentTarget = this.lastTarget) : (this.currentTarget = this.lastTarget = first);
                              break;
                           case "Switch":
                              if (this.switchTicks++ > this.switchCooldown.get().intValue()) {
                                 this.lastTarget = first;
                                 this.switchTicks = 0;
                              }

                              target = this.lastTarget == null ? (this.currentTarget = this.lastTarget = first) : (this.currentTarget = this.lastTarget);
                              break;
                           case "Multi":
                              for(LivingEntity entity : targets) {
                                 this.hit(player, entity);
                              }

                              return;
                        }

                        if (hasRots) {
                           this.applyRots(player, target);
                        }

                        if (this.rotations != null) {
                           look.setPitch(this.rotations[0]);
                           look.setYaw(this.rotations[1]);
                        }

                        this.hit(player, target);
                  }
               }
            }
      }
   }

   void hit(LocalPlayer player, LivingEntity target) {
      KillauraEvent killauraEvent = new KillauraEvent();
      this.client().getEventManager().checkAndDispatch(killauraEvent);
      double delay = (double)20.0F / (double)this.cps.get().intValue();
      double remainder = delay % (double)1.0F;
      if (!killauraEvent.isCancelled()) {
         if ((double)this.cpsCap >= delay || remainder != (double)0.0F && (double)ThreadLocalRandom.current().nextInt(0, 100) > remainder * (double)100.0F) {
            if (!this.noSwing.get()) {
               player.swing(InteractionHand.MAIN_HAND);
            } else {
               player.swing(InteractionHand.MAIN_HAND, false);
            }

            this.cpsCap = 0;
            double distance = player.distanceToSqr(target);
            if (this.raytrace.get() && distance > (double)1.0F) {
               Vec3 vec3 = player.getEyePosition();
               float pitch = player.getXRot();
               float yaw = player.getYRot();
               if (this.rotations != null) {
                  pitch = this.rotations[0];
                  yaw = this.rotations[1];
               }

               Vec3 vec31 = player.calculateViewVector(pitch, yaw);
               Vec3 vec32 = vec3.add(vec31.x * (double)6.0F, vec31.y * (double)6.0F, vec31.z * (double)6.0F);
               AABB aabb = player.getBoundingBox().expandTowards(vec31.scale((double)6.0F)).inflate((double)1.0F, (double)1.0F, (double)1.0F);
               EntityHitResult hit = ProjectileUtil.getEntityHitResult(player, vec3, vec32, aabb, (entityIn) -> entityIn.getId() == target.getId(), player.distanceToSqr(target));
               if (hit == null) {
                  return;
               }
            }

            player.connection.send(ServerboundInteractPacket.createAttackPacket(target, false));
         }

      }
   }

   void applyRots(LocalPlayer player, LivingEntity target) {
      float[] previousRots = this.rotations == null ? new float[]{player.xRotLast, player.yRotLast} : this.rotations;
      this.rotations = LookHelper.limitAngleChange(previousRots, LookHelper.getLivingEntityRots(target, LookHelper.RotationType.valueOf(this.rotationsType.get().toUpperCase()), previousRots), this.angleLimit.get().floatValue());
      if (this.sensitivity.get()) {
         this.rotations = LookHelper.applyGCD(previousRots, this.rotations);
      }

   }

   static class DistanceComparator implements Comparator<LivingEntity> {
      final Vec3 position;

      DistanceComparator(Vec3 position) {
         this.position = position;
      }

      public int compare(LivingEntity first, LivingEntity second) {
         return this.position.distanceTo(first.position()) < this.position.distanceTo(second.position()) ? -1 : 1;
      }
   }

   static class HealthComparator implements Comparator<LivingEntity> {
      public int compare(LivingEntity first, LivingEntity second) {
         return first.getHealth() < second.getHealth() ? -1 : 1;
      }
   }
}
