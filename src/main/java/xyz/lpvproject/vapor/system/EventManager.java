package xyz.lpvproject.vapor.system;

import com.google.common.collect.Maps;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import org.apache.commons.compress.utils.Lists;
import org.jetbrains.annotations.Nullable;
import xyz.lpvproject.vapor.Client;
import xyz.lpvproject.vapor.features.Feature;
import xyz.lpvproject.vapor.system.enums.EventType;
import xyz.lpvproject.vapor.system.event.VaporEvent;
import xyz.lpvproject.vapor.system.event.VaporTask;
import xyz.lpvproject.vapor.system.event.impl.KeyboardEvent;

public class EventManager {
    final Map<EventType, List<VaporTask>> periodicTasks = Maps.newConcurrentMap();
    final Executor executor = Executors.newFixedThreadPool(5);
    final Collection<Feature> features;

    public EventManager() {
        this.features = Client.INSTANCE.getFeatureManager().modules.values();

        for (EventType type : EventType.values()) {
            this.periodicTasks.put(type, Lists.newArrayList());
        }
    }

    public void checkAndDispatch(VaporEvent event) {
        if (!event.isAsync()) {
            this.dispatch(event);
        } else {
            this.executor.execute(() -> this.dispatch(event));
        }
    }

    public void addEventTask(EventType type, Function<VaporEvent, Boolean> task) {
        ((List<VaporTask>) this.periodicTasks.get(type)).add(new VaporTask(task, -1, null));
    }

    public void addEventTask(EventType type, Function<VaporEvent, Boolean> task, int timeout, @Nullable Runnable timeoutTask) {
        ((List<VaporTask>) this.periodicTasks.get(type)).add(new VaporTask(task, timeout, timeoutTask));
    }

    void dispatch(VaporEvent event) {
        if (event.type == EventType.MOTION_PRE) {
            this.executor.execute(() -> this.periodicTasks.values().forEach(tasks -> {
                tasks.forEach(VaporTask::tick);
                tasks.removeAll(tasks.stream().filter(VaporTask::isMarked).collect(Collectors.toList()));
            }));
        }

        List<VaporTask> vaporTasks = this.periodicTasks.get(event.type);
        if (Minecraft.getInstance().player == null) {
            if (!vaporTasks.isEmpty()) {
                vaporTasks.clear();
            }
        } else {
            vaporTasks.removeAll(vaporTasks.stream()
                    .filter(task -> task.getTask().apply(event))
                    .collect(Collectors.toList()));
        }

        if (event.type == EventType.KEYBOARD) {
            int key = ((KeyboardEvent) event).getKeyCode();
            this.features.stream()
                    .filter(f -> f.getBinding() == key)
                    .forEach(Feature::toggle);
        }

        this.features.stream()
                .filter(Feature::isEnabled)
                .forEach(f -> f.onEvent(event));
    }
}
