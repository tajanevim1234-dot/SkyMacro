package skymacro.logic;

import net.minecraft.client.MinecraftClient;
import skymacro.config.MacroConfig;
import skymacro.input.MacroInput;

import java.util.Random;

public class MacroLogic {
    private static final MacroState STATE = new MacroState();
    private static final Random RANDOM = new Random();

    public static void toggle() {
        if (STATE.running) {
            stop();
        } else {
            start();
        }
    }

    public static void start() {
        STATE.running = true;
        STATE.started = false;
        STATE.goLeft = MacroConfig.startLeft;

        long now = System.currentTimeMillis();
        STATE.startTime = now;
        STATE.phaseStartTime = now;

        STATE.inForwardPhase = false;
        STATE.inMicroPause = false;
        STATE.microPauseEndTime = 0L;
        STATE.nextMicroPauseTime = 0L;

        STATE.currentSideDuration = getRandomSideDuration();
        STATE.currentForwardDuration = getRandomForwardDuration();
        scheduleNextMicroPause();

        System.out.println("[Macro] Started");
    }

    public static void stop() {
        STATE.running = false;
        STATE.started = false;
        STATE.inForwardPhase = false;
        STATE.inMicroPause = false;

        MinecraftClient client = MinecraftClient.getInstance();
        MacroInput.stopAll(client);

        System.out.println("[Macro] Stopped");
    }

    public static void tick(MinecraftClient client) {
        if (!canRun(client)) {
            return;
        }

        long now = System.currentTimeMillis();

        if (!STATE.started) {
            if (!handleStartDelay(client, now)) {
                return;
            }
        }

        if (STATE.inMicroPause) {
            if (!handleMicroPause(client, now)) {
                return;
            }
        }

        if (now >= STATE.nextMicroPauseTime) {
            startMicroPause(client, now);
            return;
        }

        updateMovement(client, now);
    }

    private static boolean canRun(MinecraftClient client) {
        return STATE.running && client != null && client.player != null;
    }

    private static boolean handleStartDelay(MinecraftClient client, long now) {
        long delayMs = (long) (MacroConfig.startDelaySeconds * 1000.0);

        if (now - STATE.startTime < delayMs) {
            MacroInput.stopAll(client);
            return false;
        }

        STATE.started = true;
        STATE.phaseStartTime = now;
        STATE.inForwardPhase = false;
        STATE.currentSideDuration = getRandomSideDuration();
        STATE.currentForwardDuration = getRandomForwardDuration();
        scheduleNextMicroPause();

        return true;
    }

    private static boolean handleMicroPause(MinecraftClient client, long now) {
        if (now >= STATE.microPauseEndTime) {
            STATE.inMicroPause = false;

            long pauseDuration = STATE.microPauseEndTime - STATE.microPauseStartTime;
            STATE.phaseStartTime += pauseDuration;

            scheduleNextMicroPause();
            return true;
        }

        MacroInput.stopAll(client);
        return false;
    }

    private static void startMicroPause(MinecraftClient client, long now) {
        STATE.inMicroPause = true;
        STATE.microPauseStartTime = now;
        STATE.microPauseEndTime = now + getRandomMicroPauseDuration();
        MacroInput.stopAll(client);
    }

    private static void updateMovement(MinecraftClient client, long now) {
        boolean pressForward = MacroConfig.holdWAlways;
        boolean pressLeft = false;
        boolean pressRight = false;
        boolean pressAttack = MacroConfig.holdLeftClick;

        if (!STATE.inForwardPhase) {
            if (MacroConfig.alternateSides) {
                pressLeft = STATE.goLeft;
                pressRight = !STATE.goLeft;
            } else {
                pressLeft = MacroConfig.startLeft;
                pressRight = !MacroConfig.startLeft;
            }

            if (now - STATE.phaseStartTime >= STATE.currentSideDuration) {
                STATE.inForwardPhase = true;
                STATE.phaseStartTime = now;
                STATE.currentForwardDuration = getRandomForwardDuration();

                pressLeft = false;
                pressRight = false;

                if (!MacroConfig.holdWAlways) {
                    pressForward = MacroConfig.holdW;
                }
            }
        } else {
            if (!MacroConfig.holdWAlways) {
                pressForward = MacroConfig.holdW;
            }

            if (now - STATE.phaseStartTime >= STATE.currentForwardDuration) {
                STATE.inForwardPhase = false;
                STATE.phaseStartTime = now;

                if (MacroConfig.alternateSides) {
                    STATE.goLeft = !STATE.goLeft;
                }

                STATE.currentSideDuration = getRandomSideDuration();

                if (!MacroConfig.holdWAlways) {
                    pressForward = false;
                }

                if (MacroConfig.alternateSides) {
                    pressLeft = STATE.goLeft;
                    pressRight = !STATE.goLeft;
                } else {
                    pressLeft = MacroConfig.startLeft;
                    pressRight = !MacroConfig.startLeft;
                }
            }
        }

        MacroInput.applyKeys(client, pressForward, pressLeft, pressRight, pressAttack);
    }

    private static long getRandomSideDuration() {
        long base = (long) (MacroConfig.sideIntervalSeconds * 1000.0);
        long randomExtra = (long) (RANDOM.nextDouble() * 1500.0);
        return base + randomExtra;
    }

    private static long getRandomForwardDuration() {
        long base = (long) (MacroConfig.holdWAfterSideSeconds * 1000.0);
        long randomExtra = (long) (RANDOM.nextDouble() * 500.0);
        return base + randomExtra;
    }

    private static long getRandomMicroPauseDuration() {
        return 1000L + RANDOM.nextInt(4001);
    }

    private static void scheduleNextMicroPause() {
        long minDelay = 180000L;
        long maxExtra = 120000L;
        STATE.nextMicroPauseTime = System.currentTimeMillis() + minDelay + RANDOM.nextInt((int) maxExtra + 1);
    }

    public static boolean isRunning() {
        return STATE.running;
    }
}