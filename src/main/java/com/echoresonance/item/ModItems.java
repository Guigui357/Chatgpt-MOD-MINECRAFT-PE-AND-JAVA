package com.echoresonance.item;

import com.echoresonance.EchoResonance;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

/**
 * Registry central de itens do mod.
 * Mesmo padrão clássico (pré-1.21.2) usado em ModBlocks.
 */
public class ModItems {

    public static final Item RESONANT_WAND = Registry.register(
            Registries.ITEM,
            Identifier.of(EchoResonance.MOD_ID, "resonant_wand"),
            new ResonantWandItem(new Item.Settings().maxCount(1))
    );

    /**
     * Força o carregamento estático da classe a partir de
     * EchoResonance.onInitialize().
     */
    public static void initialize() {
    }
}
