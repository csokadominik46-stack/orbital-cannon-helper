package com.orbitalcannon;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class OrbitalCannonClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        registerCommands();
        registerFishingRodHook();
        ClientTickEvents.END_CLIENT_TICK.register(SnapController::onClientTick);
    }

    private void registerFishingRodHook() {
        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (!world.isClientSide()) {
                return InteractionResult.PASS;
            }

            ItemStack stack = player.getItemInHand(hand);
            if (stack.is(Items.FISHING_ROD)) {
                String itemName = stack.getHoverName().getString();
                // Trigger when reeling in (pulling back) a fishing rod named "stab"
                if ("stab".equalsIgnoreCase(itemName.trim()) && player.fishing != null) {
                    SnapController.triggerFromStabRod(Minecraft.getInstance());
                }
            }
            return InteractionResult.PASS;
        });
    }

    private void registerCommands() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            // /set orgin <x> <z>
            dispatcher.register(ClientCommands.literal("set")
                .then(ClientCommands.literal("orgin")
                    .then(ClientCommands.argument("x", DoubleArgumentType.doubleArg())
                        .then(ClientCommands.argument("z", DoubleArgumentType.doubleArg())
                            .executes(ctx -> {
                                CannonConfig.originX = DoubleArgumentType.getDouble(ctx, "x");
                                CannonConfig.originZ = DoubleArgumentType.getDouble(ctx, "z");
                                ctx.getSource().sendFeedback(Component.literal(
                                    String.format("§a[Cannon] Origin set to X=%.3f, Z=%.3f", CannonConfig.originX, CannonConfig.originZ)
                                ));
                                return 1;
                            })
                        )
                    )
                )
            );

            // /set origin (correct spelling) <x> <z>
            dispatcher.register(ClientCommands.literal("set")
                .then(ClientCommands.literal("origin")
                    .then(ClientCommands.argument("x", DoubleArgumentType.doubleArg())
                        .then(ClientCommands.argument("z", DoubleArgumentType.doubleArg())
                            .executes(ctx -> {
                                CannonConfig.originX = DoubleArgumentType.getDouble(ctx, "x");
                                CannonConfig.originZ = DoubleArgumentType.getDouble(ctx, "z");
                                ctx.getSource().sendFeedback(Component.literal(
                                    String.format("§a[Cannon] Origin set to X=%.3f, Z=%.3f", CannonConfig.originX, CannonConfig.originZ)
                                ));
                                return 1;
                            })
                        )
                    )
                )
            );

            // /fishing rod <ticks>
            dispatcher.register(ClientCommands.literal("fishing")
                .then(ClientCommands.literal("rod")
                    .then(ClientCommands.argument("ticks", IntegerArgumentType.integer(0))
                        .executes(ctx -> {
                            CannonConfig.fishingRodDelayTicks = IntegerArgumentType.getInteger(ctx, "ticks");
                            ctx.getSource().sendFeedback(Component.literal(
                                "§a[Cannon] Fishing rod pull delay set to " + CannonConfig.fishingRodDelayTicks + " ticks."
                            ));
                            return 1;
                        })
                    )
                )
            );

            // /betwen <ticks>
            dispatcher.register(ClientCommands.literal("betwen")
                .then(ClientCommands.argument("ticks", IntegerArgumentType.integer(0))
                    .executes(ctx -> {
                        CannonConfig.betweenSnapsTicks = IntegerArgumentType.getInteger(ctx, "ticks");
                        ctx.getSource().sendFeedback(Component.literal(
                            "§a[Cannon] Delay between snaps set to " + CannonConfig.betweenSnapsTicks + " ticks."
                        ));
                        return 1;
                    })
                )
            );

            // /tick <ticks> (alias for /betwen)
            dispatcher.register(ClientCommands.literal("tick")
                .then(ClientCommands.argument("ticks", IntegerArgumentType.integer(0))
                    .executes(ctx -> {
                        CannonConfig.betweenSnapsTicks = IntegerArgumentType.getInteger(ctx, "ticks");
                        ctx.getSource().sendFeedback(Component.literal(
                            "§a[Cannon] Delay between snaps set to " + CannonConfig.betweenSnapsTicks + " ticks."
                        ));
                        return 1;
                    })
                )
            );

            // /switch
            dispatcher.register(ClientCommands.literal("switch")
                .executes(ctx -> {
                    CannonConfig.switched = !CannonConfig.switched;
                    ctx.getSource().sendFeedback(Component.literal(
                        CannonConfig.switched
                            ? "§e[Cannon] Counters SWITCHED (X <-> Z)."
                            : "§a[Cannon] Counters restored to NORMAL (X -> X, Z -> Z)."
                    ));
                    return 1;
                })
            );

            // /test - generates random 15-bit binary patterns for X and Z using /betwen timing
            dispatcher.register(ClientCommands.literal("test")
                .executes(ctx -> {
                    SnapController.triggerTest(Minecraft.getInstance());
                    return 1;
                })
            );
        });
    }
}
