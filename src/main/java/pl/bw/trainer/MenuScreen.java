package pl.bw.trainer;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    // nazwa i orientacyjne CPS - zmień pod siebie
    private static final String[] NAMES = {"Godbridge", "Drag click", "Speedbridge", "Ninja bridge"};
    private static final int[] CPS = {14, 28, 10, 10};

    public MenuScreen() {
        super(Text.literal("Bridge Trainer"));
    }

    @Override
    protected void init() {
        int left = width / 2 - 155;
        int right = width / 2 + 5;
        for (int i = 0; i < NAMES.length; i++) {
            int n = i;
            addDrawableChild(ButtonWidget.builder(Text.literal(NAMES[n] + " (" + CPS[n] + " CPS)"), b -> {
                Trainer.style = NAMES[n];
                Trainer.buildCps = CPS[n];
                clearAndInit();
            }).dimensions(left, 45 + n * 22, 150, 20).build());
        }

        addDrawableChild(ButtonWidget.builder(toggleText(), b -> {
            Trainer.enabled = !Trainer.enabled;
            b.setMessage(toggleText());
        }).dimensions(right, 45, 150, 20).build());

        addDrawableChild(new SliderWidget(right, 67, 150, 20, Text.empty(), (Trainer.cps - 1) / 34.0) {
            { updateMessage(); }

            @Override
            protected void updateMessage() {
                setMessage(Text.literal("CPS (LPM): " + Trainer.cps));
            }

            @Override
            protected void applyValue() {
                Trainer.cps = 1 + (int) Math.round(value * 34); // 1-35
            }
        });
    }

    private Text toggleText() {
        return Text.literal("Autoclicker: " + (Trainer.enabled ? "WŁ" : "WYŁ"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, "Styl: " + Trainer.style, width / 2, 20, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, "PPM: styl budowania, LPM: autoclicker (tylko singleplayer)", width / 2, 32, 0xAAAAAA);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
