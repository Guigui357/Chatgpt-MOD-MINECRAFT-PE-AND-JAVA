package com.echoresonance.block;

import com.echoresonance.EchoResonance;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

/**
 * Registry central de blocos do mod.
 *
 * Padrão de registro verificado em fabricmc.net/wiki (tutorial de
 * blocos) para Minecraft 1.21.1, ou seja, ANTES da reescrita de
 * registro de 1.21.2 (que passou a exigir RegistryKey dentro do
 * próprio Settings). Para 1.21.1 o padrão clássico
 * Registry.register(Registries.BLOCK, Identifier, Block) ainda
 * é válido.
 */
public class ModBlocks {

    public static final Block ECHO_RESONATOR = registerBlockWithItem(
            "echo_resonator",
            new EchoResonatorBlock(AbstractBlock.Settings.create().strength(3.0f, 6.0f))
    );

    private static Block registerBlockWithItem(String name, Block block) {
        Identifier id = Identifier.of(EchoResonance.MOD_ID, name);

        Block registeredBlock = Registry.register(Registries.BLOCK, id, block);

        // Registra também o BlockItem correspondente, para que o
        // bloco possa ser obtido no inventário e colocado no mundo.
        Registry.register(
                Registries.ITEM,
                id,
                new BlockItem(registeredBlock, new Item.Settings())
        );

        return registeredBlock;
    }

    /**
     * Método vazio usado apenas para forçar o carregamento estático
     * desta classe a partir de EchoResonance.onInitialize().
     * Sem essa chamada explícita, os campos "static final" acima
     * poderiam nunca ser inicializados (classe nunca carregada).
     */
    public static void initialize() {
    }
}
