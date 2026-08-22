package com.echoresonance.blockentity;

import com.echoresonance.EchoResonance;
import com.echoresonance.util.EchoState;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * BlockEntity principal do mod.
 *
 * Nesta etapa (MVP - Etapa 3), ela só guarda:
 *  - o estado atual (IDLE / RECORDING / PLAYING)
 *  - um contador de ticks (currentTick), usado como "relógio" da
 *    gravação/reprodução, conforme decidido: 20 ticks = 1 segundo,
 *    sem System.currentTimeMillis(), sem Threads.
 *
 * A gravação real de eventos (EchoEvent/EchoSequence) e a
 * reprodução da alavanca serão adicionadas nas Etapas 6 e 7.
 *
 * Assinaturas verificadas em:
 *  - maven.fabricmc.net/docs/yarn-1.21.1+build.3/.../BlockEntity.html
 *    (writeNbt/readNbt com RegistryWrapper.WrapperLookup)
 *  - wiki.fabricmc.net/tutorial:blockentity (padrão de tick estático)
 */
public class EchoResonatorBlockEntity extends BlockEntity {

    private EchoState state = EchoState.IDLE;
    private int currentTick = 0;

    public EchoResonatorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ECHO_RESONATOR, pos, state);
    }

    // ---------------------------------------------------------------
    // Ticker estático — chamado pelo Block via validateTicker().
    // ---------------------------------------------------------------
    public static void tick(World world, BlockPos pos, BlockState state, EchoResonatorBlockEntity blockEntity) {
        // Toda a lógica deve rodar apenas no lado lógico do servidor.
        if (world.isClient) {
            return;
        }

        switch (blockEntity.state) {
            case RECORDING -> {
                blockEntity.currentTick++;
                // Limite de segurança do MVP: 10 segundos = 200 ticks.
                // (A gravação real de eventos entra na Etapa 6.)
                if (blockEntity.currentTick >= 200) {
                    EchoResonance.LOGGER.info("[EchoResonator] Gravação atingiu limite de 200 ticks, parando automaticamente em {}.", pos);
                    blockEntity.stopRecording();
                }
            }
            case PLAYING -> {
                blockEntity.currentTick++;
                // Sem sequência gravada ainda (Etapa 6/7), então o
                // playback não faz nada além de contar e finalizar.
                if (blockEntity.currentTick >= 200) {
                    blockEntity.stopPlaying();
                }
            }
            case IDLE -> {
                // Nada a fazer.
            }
        }
    }

    // ---------------------------------------------------------------
    // Transições de estado (regras definidas e aprovadas)
    // ---------------------------------------------------------------

    public boolean startRecording() {
        if (this.state != EchoState.IDLE) {
            EchoResonance.LOGGER.warn("[EchoResonator] Transição inválida: {} -> RECORDING em {}", this.state, this.pos);
            return false;
        }
        this.state = EchoState.RECORDING;
        this.currentTick = 0;
        markDirty();
        return true;
    }

    public boolean stopRecording() {
        if (this.state != EchoState.RECORDING) {
            EchoResonance.LOGGER.warn("[EchoResonator] Transição inválida: {} -> IDLE (stopRecording) em {}", this.state, this.pos);
            return false;
        }
        this.state = EchoState.IDLE;
        markDirty();
        return true;
    }

    public boolean startPlaying() {
        if (this.state != EchoState.IDLE) {
            EchoResonance.LOGGER.warn("[EchoResonator] Transição inválida: {} -> PLAYING em {}", this.state, this.pos);
            return false;
        }
        this.state = EchoState.PLAYING;
        this.currentTick = 0;
        markDirty();
        return true;
    }

    public boolean stopPlaying() {
        if (this.state != EchoState.PLAYING) {
            EchoResonance.LOGGER.warn("[EchoResonator] Transição inválida: {} -> IDLE (stopPlaying) em {}", this.state, this.pos);
            return false;
        }
        this.state = EchoState.IDLE;
        markDirty();
        return true;
    }

    // ---------------------------------------------------------------
    // Getters
    // ---------------------------------------------------------------

    public EchoState getState() {
        return this.state;
    }

    public int getCurrentTick() {
        return this.currentTick;
    }

    // ---------------------------------------------------------------
    // Persistência NBT
    // ---------------------------------------------------------------

    @Override
    protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        super.writeNbt(nbt, registries);
        nbt.putString("state", this.state.name());
        nbt.putInt("currentTick", this.currentTick);
    }

    @Override
    protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        super.readNbt(nbt, registries);

        // IMPORTANTE: em 1.21.1, NbtCompound.getString/getInt ainda NÃO
        // possuem o overload com valor default (isso só foi introduzido
        // na 1.21.5). Por isso usamos contains() antes de ler, e a forma
        // antiga getString(key)/getInt(key), que retorna "" / 0 quando
        // a chave não existe.
        if (nbt.contains("state")) {
            String stateName = nbt.getString("state");
            try {
                this.state = EchoState.valueOf(stateName);
            } catch (IllegalArgumentException e) {
                EchoResonance.LOGGER.warn("[EchoResonator] Estado NBT inválido '{}' em {}, usando IDLE.", stateName, this.pos);
                this.state = EchoState.IDLE;
            }
        } else {
            this.state = EchoState.IDLE;
        }

        this.currentTick = nbt.contains("currentTick") ? nbt.getInt("currentTick") : 0;
    }
}
