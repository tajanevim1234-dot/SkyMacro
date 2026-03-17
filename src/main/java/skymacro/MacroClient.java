package skymacro;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import skymacro.config.MacroConfig;
import skymacro.logic.MacroLogic;
import skymacro.logic.rotation.MacroRotation;
import skymacro.peststracker.ChatListener;
import skymacro.peststracker.PestMacro;
import skymacro.ui.MacroSettingsScreen;

public class MacroClient implements ClientModInitializer {
    private static KeyBinding openSettingsKey;
    private static KeyBinding toggleMacroKey;
    private static KeyBinding togglePestsKey;
    private static KeyBinding applyCameraKey;

    @Override
    public void onInitializeClient() {
        MacroConfig.load();
        if (MacroConfig.pestMacroEnabled) {
            PestMacro.loadState(true);
        }

        KeyBinding.Category macroCategory =
                KeyBinding.Category.create(Identifier.of("macro", "keys"));

        openSettingsKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.macro.open_settings", InputUtil.Type.KEYSYM,
                        InputUtil.GLFW_KEY_O, macroCategory)
        );
        toggleMacroKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.macro.toggle", InputUtil.Type.KEYSYM,
                        InputUtil.GLFW_KEY_K, macroCategory)
        );
        togglePestsKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.macro.toggle_pests", InputUtil.Type.KEYSYM,
                        InputUtil.GLFW_KEY_J, macroCategory)
        );
        applyCameraKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.macro.apply_camera", InputUtil.Type.KEYSYM,
                        InputUtil.GLFW_KEY_P, macroCategory)
        );

        ChatListener.register();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openSettingsKey.wasPressed()) {
                client.setScreen(new MacroSettingsScreen(client.currentScreen));
            }
            while (toggleMacroKey.wasPressed()) {
                MacroLogic.toggle();
            }
            while (togglePestsKey.wasPressed()) {
                PestMacro.toggleActive();
            }
            while (applyCameraKey.wasPressed()) {
                MacroRotation.applyRotation(client);
                System.out.println("[Macro] Camera applied");
            }

            MacroLogic.tick(client);
            PestMacro.tick(client);
        });
    }
}