package skymacro.input;

import net.minecraft.client.MinecraftClient;

public class MacroInput {

    public static void applyKeys(MinecraftClient client, boolean forward, boolean left, boolean right, boolean attack) {
        if (client == null) return;

        client.options.forwardKey.setPressed(forward);
        client.options.leftKey.setPressed(left);
        client.options.rightKey.setPressed(right);
        client.options.attackKey.setPressed(attack);
    }

    public static void stopAll(MinecraftClient client) {
        applyKeys(client, false, false, false, false);
    }
}