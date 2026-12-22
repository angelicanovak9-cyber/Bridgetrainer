package pl.bw.trainer;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class Trainer implements ClientModInitializer {
    public static int cps = 10; // LPM
    public static int buildCps = 0; // PPM, 0 = wyłączone
    public static boolean enabled = false;
    public static String style = "brak";
    private boolean wasDown;
    private double pendingLeft, pendingRight;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.START_CLIENT_TICK.register(this::tick);
    }

    private void tick(MinecraftClient client) {
        boolean down = InputUtil.isKeyPressed(client.getWindow().getHandle(), GLFW.GLFW_KEY_9);
        if (down && !wasDown && client.currentScreen == null && client.player != null) {
            client.setScreen(new MenuScreen());
        }
        wasDown = down;

        // tylko singleplayer (bez LAN i serwerów)
        if (!client.isInSingleplayer() || client.currentScreen != null) {
            pendingLeft = pendingRight = 0;
            return;
        }
        pendingRight = click(client.options.useKey, buildCps, pendingRight);
        pendingLeft = click(client.options.attackKey, enabled ? cps : 0, pendingLeft);
    }

    private double click(KeyBinding binding, int rate, double pending) {
        if (rate == 0 || !binding.isPressed()) return 0;
        pending += rate / 20.0; // 20 ticków na sekundę
        InputUtil.Key key = InputUtil.fromTranslationKey(binding.getBoundKeyTranslationKey());
        while (pending >= 1) {
            KeyBinding.onKeyPressed(key);
            pending--;
        }
        return pending;
    }
}
