package skymacro.ui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class MacroSettingsScreen extends Screen {

    private final Screen parent;

    public MacroSettingsScreen(Screen parent) {
        super(Text.literal("Macro Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int y = this.height / 2 - 30;

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Movement Settings"),
                button -> {
                    if (this.client != null) {
                        this.client.setScreen(new MovementSettingsScreen(this));
                    }
                }
        ).dimensions(centerX - 75, y, 150, 20).build());

        y += 28;

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Camera Settings"),
                button -> {
                    if (this.client != null) {
                        this.client.setScreen(new CameraSettingsScreen(this));
                    }
                }
        ).dimensions(centerX - 75, y, 150, 20).build());

        y += 35;

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Close"),
                button -> close()
        ).dimensions(centerX - 75, y, 150, 20).build());
    }

    @Override
    public void close() {
        if (this.client != null) {
            this.client.setScreen(parent);
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                this.title,
                this.width / 2,
                25,
                0xFFFFFF
        );
    }
}