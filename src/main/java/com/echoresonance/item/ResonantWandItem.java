package com.echoresonance.item;

import com.echoresonance.blockentity.EchoResonatorBlockEntity;
import com.echoresonance.network.EchoNetworking;
import com.echoresonance.screen.EchoRecorderScreen;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Ferramenta usada para interagir com o Echo Resonator.
 *
 * Item.useOnBlock é chamado tanto no lado lógico do cliente quanto
 * no lado lógico do servidor para a MESMA interação (confirmado em
 * yarn-1.21.1+build.1). Aproveitamos isso:
 *
 *  - No cliente: abre a tela (EchoRecorderScreen) imediatamente.
 *  - No servidor: localiza o BlockEntity e manda o estado atual
 *    de volta via EchoStateS2CPayload, para a tela recém-aberta
 *    atualizar o texto assim que a resposta chegar.
 */
public class ResonantWandItem extends Item {

    public ResonantWandItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();
        BlockPos pos = context.getBlockPos();

        BlockEntity blockEntity = world.getBlockEntity(pos);
        if (!(blockEntity instanceof EchoResonatorBlockEntity echo)) {
            // Bloco clicado não é um Echo Resonator: não faz nada,
            // deixa outras interações (ex: colocar bloco) acontecerem.
            return ActionResult.PASS;
        }

        if (world.isClient) {
            MinecraftClient.getInstance().setScreen(new EchoRecorderScreen(pos));
        } else if (context.getPlayer() instanceof ServerPlayerEntity serverPlayer) {
            EchoNetworking.sendStateToPlayer(serverPlayer, pos, echo);
        }

        return ActionResult.SUCCESS;
    }
}
