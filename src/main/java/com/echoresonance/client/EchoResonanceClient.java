package com.echoresonance.client;

import com.echoresonance.network.EchoNetworking;
import com.echoresonance.screen.EchoRecorderScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;

/**
 * Entry point client-only.
 *
 * Registra o receptor de EchoStateS2CPayload: quando o servidor
 * manda o estado atualizado de um Echo Resonator, verificamos se a
 * tela atualmente aberta é a EchoRecorderScreen correspondente
 * àquele bloco e, se for, atualizamos o texto exibido.
 */
public class EchoResonanceClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(EchoNetworking.EchoStateS2CPayload.ID, (payload, context) -> {
            MinecraftClient client = context.client();
            client.execute(() -> {
                if (client.currentScreen instanceof EchoRecorderScreen screen
                        && screen.getPos().equals(payload.pos())) {
                    screen.updateFromServer(payload.state(), payload.currentTick());
                }
            });
        });
    }
}

