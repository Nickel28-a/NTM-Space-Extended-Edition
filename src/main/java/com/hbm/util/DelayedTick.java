package com.hbm.util;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Consumer;

@Mod.EventBusSubscriber
public final class DelayedTick {

    private static final List<ScheduledServerTask> SERVER_TASKS = new ArrayList<>();
    private static final List<ScheduledWorldTask> WORLD_TASKS = new ArrayList<>();

    private DelayedTick() {
    }

    public static Ticket<MinecraftServer> scheduleServerEnd(MinecraftServer server, int ticks, Consumer<MinecraftServer> task) {
        return scheduleServer(server, TickEvent.Phase.END, ticks, task);
    }

    public static Ticket<MinecraftServer> scheduleServerEnd(World world, int ticks, Consumer<MinecraftServer> task) {
        return scheduleServerEnd(world.getMinecraftServer(), ticks, task);
    }

    public static Ticket<MinecraftServer> nextServerTickEnd(MinecraftServer server, Consumer<MinecraftServer> task) {
        return scheduleServerEnd(server, 1, task);
    }

    public static Ticket<MinecraftServer> nextServerTickEnd(World world, Consumer<MinecraftServer> task) {
        return scheduleServerEnd(world, 1, task);
    }

    public static Ticket<MinecraftServer> scheduleServerStart(MinecraftServer server, int ticks, Consumer<MinecraftServer> task) {
        return scheduleServer(server, TickEvent.Phase.START, ticks, task);
    }

    public static Ticket<MinecraftServer> scheduleServerStart(World world, int ticks, Consumer<MinecraftServer> task) {
        return scheduleServerStart(world.getMinecraftServer(), ticks, task);
    }

    public static Ticket<MinecraftServer> nextServerTickStart(MinecraftServer server, Consumer<MinecraftServer> task) {
        return scheduleServerStart(server, 1, task);
    }

    public static Ticket<MinecraftServer> nextServerTickStart(World world, Consumer<MinecraftServer> task) {
        return scheduleServerStart(world, 1, task);
    }

    public static Ticket<MinecraftServer> scheduleServer(MinecraftServer server, TickEvent.Phase phase, int ticks, Consumer<MinecraftServer> task) {
        Ticket<MinecraftServer> ticket = new Ticket<>(phase, task);
        if (server == null || task == null) {
            ticket.cancel();
            return ticket;
        }

        synchronized (SERVER_TASKS) {
            SERVER_TASKS.add(new ScheduledServerTask(server, Math.max(1, ticks), ticket));
        }
        return ticket;
    }

    public static Ticket<World> scheduleWorldEnd(World world, int ticks, Consumer<World> task) {
        return scheduleWorld(world, TickEvent.Phase.END, ticks, task);
    }

    public static Ticket<World> nextWorldTickEnd(World world, Consumer<World> task) {
        return scheduleWorldEnd(world, 1, task);
    }

    public static Ticket<World> scheduleWorldStart(World world, int ticks, Consumer<World> task) {
        return scheduleWorld(world, TickEvent.Phase.START, ticks, task);
    }

    public static Ticket<World> nextWorldTickStart(World world, Consumer<World> task) {
        return scheduleWorldStart(world, 1, task);
    }

    public static Ticket<World> scheduleWorld(World world, TickEvent.Phase phase, int ticks, Consumer<World> task) {
        Ticket<World> ticket = new Ticket<>(phase, task);
        if (world == null || task == null) {
            ticket.cancel();
            return ticket;
        }

        synchronized (WORLD_TASKS) {
            WORLD_TASKS.add(new ScheduledWorldTask(world.provider.getDimension(), world.getTotalWorldTime() + Math.max(1, ticks), ticket));
        }
        return ticket;
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
        if (server == null) {
            return;
        }

        synchronized (SERVER_TASKS) {
            Iterator<ScheduledServerTask> iterator = SERVER_TASKS.iterator();
            while (iterator.hasNext()) {
                ScheduledServerTask scheduled = iterator.next();
                if (scheduled.ticket.cancelled) {
                    iterator.remove();
                    continue;
                }
                if (scheduled.ticket.phase == event.phase && --scheduled.ticks <= 0) {
                    iterator.remove();
                    scheduled.ticket.runIfNotCancelled(server);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onWorldTick(TickEvent.WorldTickEvent event) {
        World world = event.world;
        synchronized (WORLD_TASKS) {
            Iterator<ScheduledWorldTask> iterator = WORLD_TASKS.iterator();
            while (iterator.hasNext()) {
                ScheduledWorldTask scheduled = iterator.next();
                if (scheduled.ticket.cancelled) {
                    iterator.remove();
                    continue;
                }
                if (scheduled.dimension == world.provider.getDimension() && scheduled.ticket.phase == event.phase && world.getTotalWorldTime() >= scheduled.dueTick) {
                    iterator.remove();
                    scheduled.ticket.runIfNotCancelled(world);
                }
            }
        }
    }

    public static final class Ticket<T> {
        private final TickEvent.Phase phase;
        private final Consumer<T> task;
        private volatile boolean cancelled;

        private Ticket(TickEvent.Phase phase, Consumer<T> task) {
            this.phase = phase;
            this.task = task;
        }

        public void cancel() {
            this.cancelled = true;
        }

        public TickEvent.Phase getPhase() {
            return phase;
        }

        public boolean isCancelled() {
            return cancelled;
        }

        private void runIfNotCancelled(T value) {
            if (!cancelled && task != null) {
                task.accept(value);
            }
        }
    }

    private static final class ScheduledServerTask {
        private int ticks;
        private final Ticket<MinecraftServer> ticket;

        private ScheduledServerTask(MinecraftServer server, int ticks, Ticket<MinecraftServer> ticket) {
            this.ticks = ticks;
            this.ticket = ticket;
        }
    }

    private static final class ScheduledWorldTask {
        private final int dimension;
        private final long dueTick;
        private final Ticket<World> ticket;

        private ScheduledWorldTask(int dimension, long dueTick, Ticket<World> ticket) {
            this.dimension = dimension;
            this.dueTick = dueTick;
            this.ticket = ticket;
        }
    }
}
