package com.echoresonance.block;

import com.echoresonance.blockentity.EchoResonatorBlockEntity;
import com.echoresonance.blockentity.ModBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/**
 * Bloco principal do mod. Possui um BlockEntity associado
 * (EchoResonatorBlockEntity) que guarda o estado (IDLE/RECORDING/
 * PLAYING) e, futuramente, a sequência gravada.
 *
 * Referência de implementação: Fabric Wiki "Adding a BlockEntity"
 * (wiki.fabricmc.net/tutorial:blockentity), verificado para o
 * padrão pré-1.21.2 (BlockWithEntity + validateTicker).
 */
public class EchoResonatorBlock extends BlockWithEntity {

    public EchoResonatorBlock(Settings settings) {
        super(settings);
    }

    /**
     * BlockWithEntity exige um codec para (de)serialização do bloco.
     * createCodec é um helper estático herdado de Block que monta o
     * MapCodec a partir do construtor (settings) -> new Block(settings).
     */
    @Override
    protected MapCodec<? extends BlockWithEntity> getCodec() {
        return createCodec(EchoResonatorBlock::new);
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new EchoResonatorBlockEntity(pos, state);
    }

    /**
     * BlockWithEntity torna o bloco invisível por padrão (para blocos
     * como sinais de entidade, que renderizam via BlockEntityRenderer).
     * Como ainda não temos um renderer customizado, usamos o modelo
     * normal (MODEL) para que a textura do blockstate seja exibida.
     */
    @Override
    protected BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    /**
     * Liga o BlockEntityType registrado (ModBlockEntities.ECHO_RESONATOR)
     * ao método estático de tick da nossa BlockEntity.
     * validateTicker garante que, se o type não bater (situação anômala),
     * retornamos null em vez de arriscar um ClassCastException.
     */
    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return validateTicker(type, ModBlockEntities.ECHO_RESONATOR, EchoResonatorBlockEntity::tick);
    }
}
