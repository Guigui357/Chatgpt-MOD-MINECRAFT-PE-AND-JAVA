package com.echoresonance;

import com.echoresonance.screen.EchoRecorderScreen;
import com.echoresonance.item.ModItems;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.ActionResult;

public class EchoResonanceClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {

        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {

            if (!world.isClient()) {
                return ActionResult.PASS;
            }

            if (!player.getStackInHand(hand).isOf(ModItems.RESONANT_WAND)) {
                return ActionResult.PASS;
            }

            MinecraftClient client = MinecraftClient.getInstance();

            if (client.currentScreen == null) {
                client.setScreen(new EchoRecorderScreen(hitResult.getBlockPos()));
            }

            return ActionResult.SUCCESS;
        });
    }
}
