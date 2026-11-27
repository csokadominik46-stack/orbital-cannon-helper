package com.orbitalcannon;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.ThreadLocalRandom;

public class SnapController {
    private static final Queue<float[]> snapQueue = new ArrayDeque<>();
    private static int waitTicks = 0;
    private static boolean active = false;

    public static void triggerFromStabRod(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null) return;

        // Raycast up to 512 blocks along look vector; fall back to player position if looking into open air
        HitResult hit = player.pick(512.0, 0.0f, false);
        double targetX;
        double targetZ;
        if (hit.getType() != HitResult.Type.MISS) {
            Vec3 loc = hit.getLocation();
            targetX = loc.x;
            targetZ = loc.z;
        } else {
            targetX = player.getX();
            targetZ = player.getZ();
        }

        double dx = targetX - CannonConfig.originX;
        double dz = targetZ - CannonConfig.originZ;

        int rawBatchesX = (int) Math.min(32767, Math.round(Math.abs(dx) / CannonConfig.BLOCKS_PER_BATCH_X));
        int rawBatchesZ = (int) Math.min(32767, Math.round(Math.abs(dz) / CannonConfig.BLOCKS_PER_BATCH_Z));

        enqueueSequence(player, rawBatchesX, rawBatchesZ, Math.max(0, CannonConfig.fishingRodDelayTicks),
            String.format("§6[Cannon]§r Target (%.1f, %.1f) | Batches X=%d, Z=%d", targetX, targetZ, rawBatchesX, rawBatchesZ));
    }

    public static void triggerTest(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null) return;

        // Generate random non-zero 15-bit values so several bits always snap
        int randX = ThreadLocalRandom.current().nextInt(1, 32768);
        int randZ = ThreadLocalRandom.current().nextInt(1, 32768);

        enqueueSequence(player, randX, randZ, 0,
            String.format("§b[Cannon Test]§r Random X=%d (%s), Z=%d (%s) | Delay=%d ticks",
                randX, Integer.toBinaryString(randX),
                randZ, Integer.toBinaryString(randZ),
                CannonConfig.betweenSnapsTicks));
    }

    private static void enqueueSequence(LocalPlayer player, int rawX, int rawZ, int initialDelayTicks, String prefixMsg) {
        int firstValue = CannonConfig.switched ? rawZ : rawX;
        int secondValue = CannonConfig.switched ? rawX : rawZ;
        float[][] firstAngles = CannonConfig.switched ? CannonConfig.Z_ANGLES : CannonConfig.X_ANGLES;
        float[][] secondAngles = CannonConfig.switched ? CannonConfig.X_ANGLES : CannonConfig.Z_ANGLES;

        snapQueue.clear();

        // Encode first 15-bit counter
        for (int bit = 0; bit < 15; bit++) {
            if (((firstValue >> bit) & 1) == 1) {
                snapQueue.add(firstAngles[bit]);
            }
        }

        // Encode second 15-bit counter
        for (int bit = 0; bit < 15; bit++) {
            if (((secondValue >> bit) & 1) == 1) {
                snapQueue.add(secondAngles[bit]);
            }
        }

        // Final send angle
        snapQueue.add(new float[]{ CannonConfig.FINAL_YAW, CannonConfig.FINAL_PITCH });

        waitTicks = initialDelayTicks;
        active = true;

        player.sendSystemMessage(
            Component.literal(String.format(
                "%s%s | Snaps=%d",
                prefixMsg,
                CannonConfig.switched ? " §e[SWITCHED]§r" : "",
                snapQueue.size()
            ))
        );
    }

    public static void onClientTick(Minecraft client) {
        if (!active) return;

        LocalPlayer player = client.player;
        if (player == null || snapQueue.isEmpty()) {
            active = false;
            snapQueue.clear();
            return;
        }

        if (waitTicks > 0) {
            waitTicks--;
            return;
        }

        float[] next = snapQueue.poll();
        if (next != null) {
            player.setYRot(next[0]);
            player.setXRot(next[1]);
            player.yRotO = next[0];
            player.xRotO = next[1];
        }

        if (snapQueue.isEmpty()) {
            active = false;
        } else {
            waitTicks = Math.max(0, CannonConfig.betweenSnapsTicks);
        }
    }
}
