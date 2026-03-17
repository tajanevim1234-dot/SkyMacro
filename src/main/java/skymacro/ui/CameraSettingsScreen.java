package skymacro.ui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import skymacro.config.MacroConfig;

public class CameraSettingsScreen extends Screen {

    private final Screen parent;

    private TextFieldWidget yawField;
    private TextFieldWidget pitchField;

    private String statusMessage = "";

    public CameraSettingsScreen(Screen parent) {
        super(Text.literal("Camera Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int labelX = centerX - 120;
        int fieldX = centerX - 20;
        int y = 80;

        yawField = new TextFieldWidget(
                this.textRenderer,
                fieldX,
                y,
                100,
                18,
                Text.literal("")
        );
        yawField.setMaxLength(20);
        yawField.setText(String.valueOf(MacroConfig.setYaw));
        this.addDrawableChild(yawField);

        y += 35;

        pitchField = new TextFieldWidget(
                this.textRenderer,
                fieldX,
                y,
                100,
                18,
                Text.literal("")
        );
        pitchField.setMaxLength(20);
        pitchField.setText(String.valueOf(MacroConfig.setPitch));
        this.addDrawableChild(pitchField);

        y += 45;

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Get Current Camera"),
                button -> getCurrentCamera()
        ).dimensions(centerX - 75, y, 150, 20).build());

        y += 35;

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Save"),
                button -> saveCamera()
        ).dimensions(centerX - 75, y, 70, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Back"),
                button -> close()
        ).dimensions(centerX + 10, y, 65, 20).build());
    }

    private void getCurrentCamera() {
        if (this.client != null && this.client.player != null) {
            yawField.setText(String.valueOf(this.client.player.getYaw()));
            pitchField.setText(String.valueOf(this.client.player.getPitch()));
            statusMessage = "Loaded current camera.";
        }
    }

    private void saveCamera() {
        try {
            double yaw = Double.parseDouble(yawField.getText().trim());
            double pitch = Double.parseDouble(pitchField.getText().trim());

            if (pitch < -90) pitch = -90;
            if (pitch > 90) pitch = 90;

            MacroConfig.setYaw = yaw;
            MacroConfig.setPitch = pitch;
            MacroConfig.save();

            pitchField.setText(String.valueOf(MacroConfig.setPitch));
            statusMessage = "Saved. Use Shift + K to apply camera.";
        } catch (NumberFormatException e) {
            statusMessage = "Yaw / Pitch must be numbers!";
        }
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

        int centerX = this.width / 2;
        int labelX = centerX - 120;

        context.drawCenteredTextWithShadow(this.textRenderer, this.title, centerX, 25, 0xFFFFFF);
        context.drawText(this.textRenderer, "Yaw", labelX, 85, 0xFFFFFFFF, false);
        context.drawText(this.textRenderer, "Pitch", labelX, 120, 0xFFFFFFFF, false);

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                "Apply camera with Shift + K",
                centerX,
                50,
                0xAAAAAA
        );

        if (!statusMessage.isEmpty()) {
            context.drawCenteredTextWithShadow(
                    this.textRenderer,
                    statusMessage,
                    centerX,
                    this.height - 25,
                    0xFF5555
            );
        }
    }
}