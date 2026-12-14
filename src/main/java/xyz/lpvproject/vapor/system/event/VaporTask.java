package xyz.lpvproject.vapor.system.event;

import java.util.function.Function;
import org.jetbrains.annotations.Nullable;

public class VaporTask {
   final Function<VaporEvent, Boolean> task;
   final int timeout;
   final Runnable timeoutTask;
   int passedTicks;
   boolean markRemoved;

   public VaporTask(Function<VaporEvent, Boolean> task, int timeout, @Nullable Runnable timeoutTask) {
      this.task = task;
      this.timeout = timeout;
      this.timeoutTask = timeoutTask;
   }

   public Function<VaporEvent, Boolean> getTask() {
      return this.task;
   }

   public int getTimeout() {
      return this.timeout;
   }

   public void tick() {
      if (this.timeout != -1 && ++this.passedTicks >= this.timeout) {
         if (this.timeoutTask != null) {
            this.timeoutTask.run();
         }

         this.mark();
      }

   }

   void mark() {
      this.markRemoved = true;
   }

   public boolean isMarked() {
      return this.markRemoved;
   }
}
