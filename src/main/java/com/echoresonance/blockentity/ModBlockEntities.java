package com.echoresonance.blockentity;

import com.echoresonance.EchoResonance;
import com.echoresonance.block.ModBlocks;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

/**
 * Registry de BlockEntityType do mod.
 *
 * Padrão verificado em wiki.fabricmc.net/tutorial:blockentity para
 * versões ANTERIORES a 1.21.2 (nossa versão alvo é 1.21.1):
 * usar FabricBlockEntityTypeBuilder.create(factory, blocks).build()
 * e registrar em Registries.BLOCK_ENTITY_TYPE.
 *
 * Nota: a partir de 1.21.2 esse builder foi removido em favor de
 * BlockEntityType.Builder direto — NÃO se aplica aqui, pois estamos
 * fixos em 1.21.1.
 */
public class ModBlockEntities {

    public static final BlockEntityType<EchoResonatorBlockEntity> ECHO_RESONATOR = register(
            "echo_resonator",
            FabricBlockEntityTypeBuilder.create(EchoResonatorBlockEntity::new, ModBlocks.ECHO_RESONATOR).build()
    );

    private static <T extends BlockEntityType<?>> T register(String path, T blockEntityType) {
        return Registry.register(
                Registries.BLOCK_ENTITY_TYPE,
                Identifier.of(EchoResonance.MOD_ID, path),
                blockEntityType
        );
    }

    /**
     * Força o carregamento estático da classe. Deve ser chamado
     * DEPOIS de ModBlocks.initialize(), pois ECHO_RESONATOR (block)
     * precisa existir antes de associá-lo ao BlockEntityType.
     */
    public static void initialize() {
    }
}
