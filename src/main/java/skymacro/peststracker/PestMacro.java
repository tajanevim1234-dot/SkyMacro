package skymacro.peststracker;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import skymacro.config.MacroConfig;

import java.util.Objects;

public class PestMacro {

    private enum State {
        IDLE,
        REACTION,
        MOVING_TO_PLOT,
        ARRIVAL_WAIT,
        PATROL,
        MOVING_TO_PEST,
        KILLING
    }

    private static State state = State.IDLE;
    private static boolean macroEnabled = false;

    private static BlockPos targetPos = null;
    private static int pestsRemaining = 0;

    private static int reactionDelay = 0;
    private static int reactionTicks = 0;
    private static int arrivalWaitTicks = 0;
    private static int ticksWaiting = 0;

    // Pohyb k plotu
    private static float moveYaw = 0f;
    private static int movePauseTicks = 0;
    private static int movePauseTimer = 0;

    // Patrol
    private static float patrolYaw = 0f;
    private static int patrolTurnTimer = 0;
    private static int patrolTurnInterval = 0;
    // Patrol waypoints – rohy plotu
    private static BlockPos[] patrolWaypoints = null;
    private static int patrolWaypointIndex = 0;

    // Pest cieľ
    private static double pestX, pestY, pestZ;
    private static boolean hasPest = false;
    private static long lastSearchTime = 0L;

    private static final java.util.Random RANDOM = new java.util.Random();

    // ── public API ──────────────────────────────────────────

    public static void toggleActive() {
        setMacroEnabled(!macroEnabled);
    }

    public static void loadState(boolean value) {
        macroEnabled = value;
        // bez správy do chatu a bez save
    }

    public static void setMacroEnabled(boolean value) {
        macroEnabled = value;
        MacroConfig.pestMacroEnabled = value;
        MacroConfig.save();

        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null && client.player != null) {
            client.player.sendMessage(
                    Text.literal("[Macro] Pest Macro: " + (macroEnabled ? "ON" : "OFF")),
                    false
            );
        }
        if (!macroEnabled) {
            stop();
        }
    }

    public static void onPestSpawned(int plotNumber, int count) {
        if (!macroEnabled) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        BlockPos target = PlotGridCalculator.getPlotCenter(plotNumber);
        if (target == null) return;

        targetPos = target;
        pestsRemaining = count;
        hasPest = false;
        ticksWaiting = 0;
        moveYaw = client.player.getYaw();
        movePauseTicks = 30 + RANDOM.nextInt(30);
        movePauseTimer = 0;

        reactionDelay = 40 + RANDOM.nextInt(80);
        reactionTicks = 0;
        arrivalWaitTicks = 10 + RANDOM.nextInt(30);

        state = State.REACTION;

        client.player.sendMessage(
                Text.literal("[Macro] " + count + "x pest v Plote " + plotNumber +
                        " → idem na X=" + target.getX() + " Z=" + target.getZ()),
                false
        );
    }

    // ── tick ────────────────────────────────────────────────

    public static void tick(MinecraftClient client) {
        if (!macroEnabled || client.player == null || client.world == null) return;

        // Vždy hľadaj pesta ak sme v plote
        if (state == State.PATROL || state == State.MOVING_TO_PEST || state == State.KILLING) {
            searchForPest(client);
        }

        switch (state) {
            case REACTION -> tickReaction();
            case MOVING_TO_PLOT -> tickMoveToPlot(client);
            case ARRIVAL_WAIT -> tickArrivalWait(client);
            case PATROL -> tickPatrol(client);
            case MOVING_TO_PEST -> tickMoveToPest(client);
            case KILLING -> tickKilling(client);
            default -> {}
        }
    }

    // ── fázy ────────────────────────────────────────────────

    private static void tickReaction() {
        reactionTicks++;
        if (reactionTicks >= reactionDelay) {
            state = State.MOVING_TO_PLOT;
        }
    }

    private static void tickMoveToPlot(MinecraftClient client) {
        double dx = client.player.getX() - targetPos.getX();
        double dz = client.player.getZ() - targetPos.getZ();
        double dist = Math.sqrt(dx * dx + dz * dz);

        if (dist <= 8) {
            client.options.forwardKey.setPressed(false);
            ticksWaiting = 0;
            state = State.ARRIVAL_WAIT;
            return;
        }

        movePauseTimer++;
        if (movePauseTimer >= movePauseTicks) {
            movePauseTimer = 0;
            client.options.forwardKey.setPressed(false);
            movePauseTicks = 30 + RANDOM.nextInt(30);
            ticksWaiting++;
            if (ticksWaiting < 3 + RANDOM.nextInt(5)) return;
            ticksWaiting = 0;
        }

        moveTowards(client, targetPos.getX(), targetPos.getZ());
    }

    private static void tickArrivalWait(MinecraftClient client) {
        ticksWaiting++;
        if (ticksWaiting >= arrivalWaitTicks) {
            ticksWaiting = 0;
            startPatrol(client);
            state = State.PATROL;
        }
    }

    private static void tickPatrol(MinecraftClient client) {
        if (hasPest) {
            client.options.forwardKey.setPressed(false);
            client.options.sprintKey.setPressed(false);
            state = State.MOVING_TO_PEST;
            return;
        }

        if (patrolWaypoints == null) {
            startPatrol(client);
            return;
        }

        BlockPos waypoint = patrolWaypoints[patrolWaypointIndex];
        double dx = waypoint.getX() - client.player.getX();
        double dz = waypoint.getZ() - client.player.getZ();
        double dist = Math.sqrt(dx * dx + dz * dz);

        if (dist < 8.0) {
            patrolWaypointIndex = (patrolWaypointIndex + 1) % patrolWaypoints.length;
            return;
        }

        moveTowards(client, waypoint.getX(), waypoint.getZ());
    }

    private static void tickMoveToPest(MinecraftClient client) {
        if (!hasPest) {
            client.options.forwardKey.setPressed(false);
            state = State.PATROL;
            startPatrol(client);
            return;
        }

        double dx = pestX - client.player.getX();
        double dy = pestY - (client.player.getY() + client.player.getEyeHeight(client.player.getPose()));
        double dz = pestZ - client.player.getZ();
        double dist = Math.sqrt(dx * dx + dz * dz);

        lookAt(client, dx, dy, dz, dist);

        if (dist <= 5.0) {
            client.options.forwardKey.setPressed(false);
            state = State.KILLING;
        } else {
            client.options.forwardKey.setPressed(true);
        }
    }

    private static void tickKilling(MinecraftClient client) {
        if (!hasPest) {
            // Pest zabitý
            client.options.useKey.setPressed(false);
            pestsRemaining--;
            System.out.println("[Macro] Pest zabitý, ostáva: " + pestsRemaining);

            if (pestsRemaining <= 0) {
                stop();
            } else {
                startPatrol(client);
                state = State.PATROL;
            }
            return;
        }

        double dx = pestX - client.player.getX();
        double dy = pestY - (client.player.getY() + client.player.getEyeHeight(client.player.getPose()));
        double dz = pestZ - client.player.getZ();
        double dist = Math.sqrt(dx * dx + dz * dz);

        lookAt(client, dx, dy, dz, dist);
        client.options.useKey.setPressed(true);
    }

    // ── helpers ─────────────────────────────────────────────

    private static void searchForPest(MinecraftClient client) {
        long now = System.currentTimeMillis();
        if (now - lastSearchTime < 100L) return;
        lastSearchTime = now;

        ArmorStandEntity closest = null;
        double closestDist = Double.MAX_VALUE;

        for (Entity entity : client.world.getEntities()) {
            if (!(entity instanceof ArmorStandEntity armorStand)) continue;
            if (!armorStand.hasCustomName()) continue;
            String name = Objects.requireNonNull(armorStand.getCustomName()).getString();
            if (!name.contains("❤")) continue;

            double d = client.player.distanceTo(armorStand);
            if (d < closestDist) {
                closestDist = d;
                closest = armorStand;
            }
        }

        if (closest != null) {
            pestX = closest.getX();
            pestY = closest.getY() - 1.0;
            pestZ = closest.getZ();
            hasPest = true;
        } else {
            hasPest = false;
        }
    }

    private static void lookAt(MinecraftClient client, double dx, double dy, double dz, double dist) {
        float targetYaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
        float targetPitch = (float) -Math.toDegrees(Math.atan2(dy, dist));

        float currentYaw = client.player.getYaw();
        float currentPitch = client.player.getPitch();

        float yawDiff = targetYaw - currentYaw;
        while (yawDiff > 180f) yawDiff -= 360f;
        while (yawDiff < -180f) yawDiff += 360f;

        float pitchDiff = targetPitch - currentPitch;

        client.player.setYaw(currentYaw + Math.signum(yawDiff) * Math.min(Math.abs(yawDiff), 8f));
        client.player.setPitch(currentPitch + Math.signum(pitchDiff) * Math.min(Math.abs(pitchDiff), 8f));
    }

    private static void moveTowards(MinecraftClient client, double x, double z) {
        double dx = x - client.player.getX();
        double dz = z - client.player.getZ();

        float targetYaw = (float) Math.toDegrees(Math.atan2(-dx, dz));

        // Bez náhodnej odchýlky – priamo na cieľ
        float diff = targetYaw - moveYaw;
        while (diff > 180f) diff -= 360f;
        while (diff < -180f) diff += 360f;

        moveYaw += Math.signum(diff) * Math.min(Math.abs(diff), 5f);
        client.player.setYaw(moveYaw);
        client.options.forwardKey.setPressed(true);
        client.options.sprintKey.setPressed(true);
    }

    private static void startPatrol(MinecraftClient client) {
        patrolTurnTimer = 0;
        if (targetPos == null) return;

        // Reset moveYaw aby patrol nezačal s divným uhlom
        if (client.player != null) {
            moveYaw = client.player.getYaw();
        }

        int cx = targetPos.getX();
        int cz = targetPos.getZ();
        int half = 28;

        patrolWaypoints = new BlockPos[]{
                new BlockPos(cx - half, targetPos.getY(), cz - half),
                new BlockPos(cx + half, targetPos.getY(), cz - half),
                new BlockPos(cx + half, targetPos.getY(), cz + half),
                new BlockPos(cx - half, targetPos.getY(), cz + half),
        };

        patrolWaypointIndex = getNearestWaypointIndex(client);
    }

    private static int getNearestWaypointIndex(MinecraftClient client) {
        if (patrolWaypoints == null || client.player == null) return 0;
        int nearest = 0;
        double nearestDist = Double.MAX_VALUE;
        for (int i = 0; i < patrolWaypoints.length; i++) {
            double dx = client.player.getX() - patrolWaypoints[i].getX();
            double dz = client.player.getZ() - patrolWaypoints[i].getZ();
            double dist = Math.sqrt(dx * dx + dz * dz);
            if (dist < nearestDist) {
                nearestDist = dist;
                nearest = i;
            }
        }
        return nearest;
    }

    public static void stop() {
        state = State.IDLE;
        targetPos = null;
        pestsRemaining = 0;
        hasPest = false;
        ticksWaiting = 0;
        reactionTicks = 0;
        movePauseTimer = 0;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null) {
            client.options.forwardKey.setPressed(false);
            client.options.useKey.setPressed(false);
            client.options.sprintKey.setPressed(false);
        }
    }
}