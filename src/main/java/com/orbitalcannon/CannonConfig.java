package com.orbitalcannon;

public class CannonConfig {
    public static double originX = 0.0;
    public static double originZ = 0.0;

    // Delay after pulling back "stab" fishing rod before snapping to first angle
    public static int fishingRodDelayTicks = 5;

    // Delay between consecutive angle snaps
    public static int betweenSnapsTicks = 2;

    // /switch toggle: swaps X and Z counter assignments
    public static boolean switched = false;

    // Batch propulsion constants (1 batch = 10 TNT)
    public static final double BLOCKS_PER_BATCH_X = 6.75;
    public static final double BLOCKS_PER_BATCH_Z = 7.82;

    // X Counter angles (16 provided; first 15 used for bits 0..14)
    public static final float[][] X_ANGLES = {
        { -132.8f, -19.3f }, // Bit 0 (1)
        { -126.0f, -19.8f }, // Bit 1 (2)
        { -121.0f, -21.3f }, // Bit 2 (4)
        { -155.0f, -22.2f }, // Bit 3 (8)
        { -110.0f, -21.7f }, // Bit 4 (16)
        { -103.3f, -25.0f }, // Bit 5 (32)
        {  -94.3f, -22.0f }, // Bit 6 (64)
        {  -84.8f, -24.6f }, // Bit 7 (128)
        {  -79.1f, -23.5f }, // Bit 8 (256)
        {  -72.1f, -24.0f }, // Bit 9 (512)
        {  -65.2f, -19.4f }, // Bit 10 (1024)
        {  -59.3f, -19.4f }, // Bit 11 (2048)
        {  -52.4f, -17.0f }, // Bit 12 (4096)
        {  -45.2f, -18.6f }, // Bit 13 (8192)
        {  -44.6f, -15.8f }, // Bit 14 (16384)
        {  -40.3f, -12.6f }  // Extra 16th angle
    };

    // Z Counter angles (16 provided; first 15 used for bits 0..14)
    public static final float[][] Z_ANGLES = {
        { -131.3f, 26.7f }, // Bit 0 (1)
        { -126.5f, 27.1f }, // Bit 1 (2)
        { -119.6f, 30.1f }, // Bit 2 (4)
        { -116.3f, 30.1f }, // Bit 3 (8)
        { -110.5f, 31.0f }, // Bit 4 (16)
        { -101.6f, 31.8f }, // Bit 5 (32)
        {  -95.9f, 34.5f }, // Bit 6 (64)
        {  -83.3f, 34.2f }, // Bit 7 (128)
        {  -79.3f, 34.8f }, // Bit 8 (256)
        {  -67.9f, 32.7f }, // Bit 9 (512)
        {  -60.1f, 31.5f }, // Bit 10 (1024)
        {  -55.0f, 29.4f }, // Bit 11 (2048)
        {  -49.7f, 26.7f }, // Bit 12 (4096)
        {  -46.9f, 28.6f }, // Bit 13 (8192)
        {  -43.9f, 27.4f }, // Bit 14 (16384)
        {  -39.7f, 25.5f }  // Extra 16th angle
    };

    // Final send angle after writing X and Z binary counters
    public static final float FINAL_YAW = -29.0f;
    public static final float FINAL_PITCH = -32.0f;
}
