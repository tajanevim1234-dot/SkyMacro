package skymacro.logic.rotation;

import net.minecraft.client.MinecraftClient;
import skymacro.config.MacroConfig;

public class MacroRotation {

    public static void applyRotation(MinecraftClient client) {
        if (client.player == null) return;

        client.player.setYaw((float) MacroConfig.setYaw);
        client.player.setPitch((float) MacroConfig.setPitch);
    }
}