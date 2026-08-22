package com.echoresonance.screen;

import com.echoresonance.network.EchoNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

/**
 * Tela simples, client-side, sem ScreenHandler/inventário (decisão
 * aprovada: opção B). Mostra o status atual (recebido via
 * EchoStateS2CPayload) e três botões que enviam EchoActionC2SPayload
 * para o servidor.
 *
 * O servidor é sempre a autoridade: os botões apenas PEDEM uma ação;
 * o texto de status só muda de verdade quando a resposta do
 * servidor chega (ver updateFromServer()).
 *
 * Assinaturas de DrawContext/Screen verificadas em
 * maven.fabricmc.net/docs/yarn-1.21.1+build.3/.../DrawContext.html
 */
public class EchoRecorderScreen extends Screen {

    private final BlockPos pos;

    // Valores exibidos na tela; só são atualizados de fato quando
    // o servidor confirma (ver updateFromServer). Começam com um
    // placeholder até a primeira resposta chegar.
    private String displayState = "...";
    private int displayTick = 0;

    public EchoRecorderScreen(BlockPos pos) {
        super(Text.literal("Echo Resonator"));
        this.pos = pos;
    }

    public BlockPos getPos() {
        return this.pos;
    }

    /**
     * Chamado pelo receptor client-side de rede (EchoNetworking)
     * quando chega um EchoStateS2CPayload referente a este bloco.
     */
    public void updateFromServer(String state, int currentTick) {
        this.displayState = state;
        this.displayTick = currentTick;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int buttonWidth = 100;
        int buttonHeight = 20;
        int startY = this.height / 2 - 10;

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Record"), button -> sendAction(EchoNetworking.ACTION_START_RECORDING))
                .dimensions(centerX - buttonWidth - 10, startY, buttonWidth, buttonHeight)
                .build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Stop"), button -> sendAction(EchoNetworking.ACTION_STOP_RECORDING))
                .dimensions(centerX - buttonWidth / 2, startY, buttonWidth, buttonHeight)
                .build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Play"), button -> sendAction(EchoNetworking.ACTION_START_PLAYING))
                .dimensions(centerX + 10, startY, buttonWidth, buttonHeight)
                .build());
    }

    private void sendAction(int action) {
        ClientPlayNetworking.send(new EchoNetworking.EchoActionC2SPayload(this.pos, action));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        int centerX = this.width / 2;

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("ECHO RESONATOR"),
                centerX,
                this.height / 2 - 50,
                0xFFFFFF
        );

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("Status: " + this.displayState + "   (tick " + this.displayTick + ")"),
                centerX,
                this.height / 2 - 30,
                0xAAAAAA
        );
    }
}
