package com.echoresonance.network;

import com.echoresonance.EchoResonance;
import com.echoresonance.blockentity.EchoResonatorBlockEntity;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Registro central de networking do mod.
 *
 * Padrão verificado em wiki.fabricmc.net/tutorial:networking (Yarn
 * mappings, não a versão Mojmap/NeoForge) para o sistema de
 * CustomPayload introduzido na 1.20.5 e ainda válido em 1.21.1:
 *
 *  1. record que implementa CustomPayload, com um CustomPayload.Id
 *     estático e um PacketCodec estático (via PacketCodec.tuple).
 *  2. Registro do "tipo" via PayloadTypeRegistry.playC2S()/playS2C().
 *  3. Registro do "receptor" via ServerPlayNetworking/ClientPlayNetworking
 *     .registerGlobalReceiver(ID, handler).
 */
public class EchoNetworking {

    // Ações possíveis enviadas pelo cliente ao servidor.
    public static final int ACTION_START_RECORDING = 0;
    public static final int ACTION_STOP_RECORDING = 1;
    public static final int ACTION_START_PLAYING = 2;

    /**
     * C2S — Cliente pede ao servidor para executar uma ação
     * (record/stop/play) no Echo Resonator na posição "pos".
     */
    public record EchoActionC2SPayload(BlockPos pos, int action) implements CustomPayload {
        public static final CustomPayload.Id<EchoActionC2SPayload> ID =
                new CustomPayload.Id<>(Identifier.of(EchoResonance.MOD_ID, "echo_action"));

        public static final PacketCodec<RegistryByteBuf, EchoActionC2SPayload> CODEC = PacketCodec.tuple(
                BlockPos.PACKET_CODEC, EchoActionC2SPayload::pos,
                PacketCodecs.INTEGER, EchoActionC2SPayload::action,
                EchoActionC2SPayload::new
        );

        @Override
        public CustomPayload.Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    /**
     * S2C — Servidor informa ao cliente o estado atual do Echo
     * Resonator na posição "pos", para a tela atualizar o texto.
     */
    public record EchoStateS2CPayload(BlockPos pos, String state, int currentTick) implements CustomPayload {
        public static final CustomPayload.Id<EchoStateS2CPayload> ID =
                new CustomPayload.Id<>(Identifier.of(EchoResonance.MOD_ID, "echo_state"));

        public static final PacketCodec<RegistryByteBuf, EchoStateS2CPayload> CODEC = PacketCodec.tuple(
                BlockPos.PACKET_CODEC, EchoStateS2CPayload::pos,
                PacketCodecs.STRING, EchoStateS2CPayload::state,
                PacketCodecs.INTEGER, EchoStateS2CPayload::currentTick,
                EchoStateS2CPayload::new
        );

        @Override
        public CustomPayload.Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    /**
     * Registra os TIPOS de payload (codec + id). Isso precisa
     * acontecer em ambos os lados (client e server), por isso é
     * chamado a partir do initializer comum (EchoResonance).
     */
    public static void registerPayloadTypes() {
        PayloadTypeRegistry.playC2S().register(EchoActionC2SPayload.ID, EchoActionC2SPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(EchoStateS2CPayload.ID, EchoStateS2CPayload.CODEC);
    }

    /**
     * Registra o RECEPTOR do lado servidor para EchoActionC2SPayload.
     * Aplica a ação no BlockEntity e devolve o estado atualizado
     * para o jogador que enviou o pedido.
     */
    public static void registerServerReceivers() {
        ServerPlayNetworking.registerGlobalReceiver(EchoActionC2SPayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            World world = player.getWorld();
            BlockPos pos = payload.pos();

            BlockEntity be = world.getBlockEntity(pos);
            if (!(be instanceof EchoResonatorBlockEntity echo)) {
                EchoResonance.LOGGER.warn("[EchoNetworking] Ação recebida para posição sem Echo Resonator: {}", pos);
                return;
            }

            switch (payload.action()) {
                case ACTION_START_RECORDING -> echo.startRecording();
                case ACTION_STOP_RECORDING -> echo.stopRecording();
                case ACTION_START_PLAYING -> echo.startPlaying();
                default -> EchoResonance.LOGGER.warn("[EchoNetworking] Ação desconhecida: {}", payload.action());
            }

            sendStateToPlayer(player, pos, echo);
        });
    }

    /**
     * Helper para enviar o estado atual de um Echo Resonator a um
     * jogador específico (usado após uma ação e também quando o
     * jogador abre a tela pela primeira vez).
     */
    public static void sendStateToPlayer(ServerPlayerEntity player, BlockPos pos, EchoResonatorBlockEntity echo) {
        ServerPlayNetworking.send(
                player,
                new EchoStateS2CPayload(pos, echo.getState().name(), echo.getCurrentTick())
        );
    }
}
