package xyz.lpvproject.vapor.screens.animation;

import net.minecraft.util.Mth;

public class Animate {
   public static int FRAME_TIME;
   float value;
   float min;
   float max;
   float speed;
   float time;
   boolean reversed;
   Easing ease;

   public Animate() {
      this.ease = Easing.LINEAR;
      this.value = 0.0F;
      this.min = 0.0F;
      this.max = 1.0F;
      this.speed = 50.0F;
      this.reversed = false;
   }

   public void reset() {
      this.time = this.min;
   }

   public Animate update() {
      if (this.reversed) {
         if (this.time > this.min) {
            this.time -= (float)FRAME_TIME * 0.001F * this.speed;
         }
      } else if (this.time < this.max) {
         this.time += (float)FRAME_TIME * 0.001F * this.speed;
      }

      this.time = Mth.clamp(this.time, this.min, this.max);
      this.value = this.getEase().ease(this.time, this.min, this.max, this.max);
      return this;
   }

   public Animate setValue(float value) {
      this.value = value;
      return this;
   }

   public Animate setMin(float min) {
      this.min = min;
      return this;
   }

   public Animate setMax(float max) {
      this.max = max;
      return this;
   }

   public Animate setSpeed(float speed) {
      this.speed = speed;
      return this;
   }

   public Animate setReversed(boolean reversed) {
      this.reversed = reversed;
      return this;
   }

   public Animate setEase(Easing ease) {
      this.ease = ease;
      return this;
   }

   public float getValue() {
      return this.value;
   }

   public float getMin() {
      return this.min;
   }

   public float getMax() {
      return this.max;
   }

   public float getSpeed() {
      return this.speed;
   }

   public boolean isReversed() {
      return this.reversed;
   }

   public Easing getEase() {
      return this.ease;
   }
}
