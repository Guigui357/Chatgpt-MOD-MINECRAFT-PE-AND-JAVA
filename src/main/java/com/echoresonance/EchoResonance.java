package com.echoresonance;

import com.echoresonance.block.ModBlocks;
import com.echoresonance.blockentity.ModBlockEntities;
import com.echoresonance.item.ModItems;
import com.echoresonance.network.EchoNetworking;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.ItemGroups;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Entry point principal do mod. Chamado pelo Fabric Loader no lado
 * comum (server + client), conforme declarado em fabric.mod.json
 * ("entrypoints" -> "main").
 *
 * Referência de padrão: Fabric Wiki - "Creating Your First Item/Block".
 */
public class EchoResonance implements ModInitializer {

    public static final String MOD_ID = "echoresonance";

    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("[Echo Resonance] Inicializando mod...");

        // Ordem importa: BlockEntities dependem dos Blocks já registrados.
        ModBlocks.initialize();
        ModBlockEntities.initialize();
        ModItems.initialize();

        // Registro dos tipos de payload (precisa acontecer em ambos
        // os lados, por isso fica no initializer comum) e do
        // receptor do lado servidor.
        EchoNetworking.registerPayloadTypes();
        EchoNetworking.registerServerReceivers();

        // Adiciona os itens do mod na aba de criativo "Ingredients"
        // apenas para testes manuais no MVP. Isso será substituído
        // por uma receita de crafting real na Etapa 9 (Resources).
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(entries -> {
            entries.add(ModItems.RESONANT_WAND);
            entries.add(ModBlocks.ECHO_RESONATOR);
        });

        LOGGER.info("[Echo Resonance] Mod inicializado com sucesso.");
    }
}
