package dev.azurite.spigot.autosave;

import dev.azurite.spigot.configs.AzuriteConfig;
import net.minecraft.server.*;
import org.bukkit.event.world.WorldSaveEvent;

import java.util.ArrayDeque;
import java.util.Queue;

public class AutoSave {

    private AutoSaveStep step;
    private final Queue<WorldServer> levelAndMapsQueue;
    private final Queue<WorldServer> saveChunksQueue;
    private final Queue<WorldServer> unloadChunksQueue;
    private final Queue<WorldServer> eventQueue;
    private long fileioStart;
    private long fileioEnd;
    private int chunkQueuedCount;

    public AutoSave() {
        this.levelAndMapsQueue = new ArrayDeque<>();
        this.saveChunksQueue = new ArrayDeque<>();
        this.unloadChunksQueue = new ArrayDeque<>();
        this.eventQueue = new ArrayDeque<>();
        this.reset();
    }

    public void queueWorld(WorldServer worldserver) {
        this.levelAndMapsQueue.add(worldserver);
        this.saveChunksQueue.add(worldserver);
        this.unloadChunksQueue.add(worldserver);
        this.eventQueue.add(worldserver);
    }

    public void reset() {
        this.levelAndMapsQueue.clear();
        this.saveChunksQueue.clear();
        this.unloadChunksQueue.clear();
        this.eventQueue.clear();
        this.step = AutoSaveStep.IDLE;
        this.chunkQueuedCount = 0;
    }

    private void moveToNextStep() {
        this.step = AutoSaveStep.nextStep(this.step);
    }

    public boolean execute() throws ExceptionWorldConflict {
        WorldServer worldServer;
        switch (this.step) {
            case IDLE:
                break;
            case START:
                if (AzuriteConfig.autoSaveMessages.getValue()) {
                    MinecraftServer.LOGGER.info("[Autosave] Started ..");
                }
                for (WorldServer world : this.saveChunksQueue) {
                    world.getAutoSaveWorldData().setLastAutosaveTimeStamp();
                }
                this.moveToNextStep();
                return this.execute();
            case SAVE_PLAYERS:
                MinecraftServer.getServer().getPlayerList().savePlayers();
                this.moveToNextStep();
                break;
            case SAVE_LEVEL_AND_MAPS:
                worldServer = this.levelAndMapsQueue.poll();
                if (worldServer != null) {
                    worldServer.saveOnlyLevel(null);
                }

                if (this.levelAndMapsQueue.isEmpty()) {
                    this.moveToNextStep();
                }

                break;
            case SAVE_CHUNKS:
                worldServer = this.saveChunksQueue.peek();
                if (worldServer != null) {
                    if (worldServer.saveOnlyChunks(false, null)) {
                        this.chunkQueuedCount += worldServer.getAutoSaveWorldData().getAutoSaveChunkCount();
                        this.saveChunksQueue.poll();
                    }
                }

                if (this.saveChunksQueue.isEmpty()) {
                    this.moveToNextStep();
                }

                break;
            case UNLOAD_CHUNKS:
                worldServer = this.unloadChunksQueue.poll();
                if (worldServer != null) {
                    worldServer.unloadOnlyUnusedChunks();
                }

                if (this.unloadChunksQueue.isEmpty()) {
                    this.moveToNextStep();
                }

                break;
            case WRITE_FILES_START:
                FileIOThread.a().setNoDelay(true);
                this.fileioStart = System.nanoTime();
                this.moveToNextStep();
                break;
            case WRITE_FILES_WAIT:
                if (FileIOThread.a().isDone()) {
                    this.fileioEnd = System.nanoTime();
                    FileIOThread.a().setNoDelay(false);
                    this.moveToNextStep();
                }
                break;
            case FIRE_WORLDSAVEEVENT:
                if (AzuriteConfig.autoSaveClearRegionFileCache.getValue()) {
                    RegionFileCache.a();
                }

                if (AzuriteConfig.autoSaveFireWorldSaveEvent.getValue()) {
                    for (WorldServer worldserver : this.eventQueue) {
                        WorldSaveEvent event = new WorldSaveEvent(worldserver.getWorld());
                        MinecraftServer.getServer().server.getPluginManager().callEvent(event);
                    }
                }
                this.moveToNextStep();
                break;
            case FINISHED:
                if (AzuriteConfig.autoSaveMessages.getValue()) {
                    MinecraftServer.LOGGER.info("[Autosave] Done. Queued {} chunks for saving. Took {} seconds to write them.", this.chunkQueuedCount, formatLongTime(this.fileioEnd - this.fileioStart));
                }
                this.reset();
                return true;
        }
        return false;
    }

    private static String formatLongTime(long duration) {
        return String.format("%.2f", ((double) (duration / 1000000L)) / 1000.0D);
    }

    public boolean isActive() {
        return this.step.isActiveState();
    }

    public void start() {
        this.step = AutoSaveStep.START;
    }

    public enum AutoSaveStep {
        IDLE(false),
        START(),
        SAVE_PLAYERS(),
        SAVE_LEVEL_AND_MAPS(),
        SAVE_CHUNKS(),
        UNLOAD_CHUNKS(),
        WRITE_FILES_START(),
        WRITE_FILES_WAIT(),
        FIRE_WORLDSAVEEVENT(),
        FINISHED();

        private final boolean activeState;

        AutoSaveStep() {
            this(true);
        }

        AutoSaveStep(boolean activeState) {
            this.activeState = activeState;
        }

        public static AutoSaveStep nextStep(AutoSaveStep current) {
            AutoSaveStep[] values = AutoSaveStep.values();
            if (current.ordinal() + 1 < values.length) {
                return values[current.ordinal() + 1];
            }
            return current;
        }

        public boolean isActiveState() {
            return this.activeState;
        }
    }
}