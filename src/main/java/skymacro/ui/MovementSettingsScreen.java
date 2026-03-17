package skymacro.ui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import skymacro.config.MacroConfig;

public class MovementSettingsScreen extends Screen {

    private final Screen parent;

    private TextFieldWidget startDelayField;
    private TextFieldWidget sideIntervalField;
    private TextFieldWidget holdWAfterSideField;

    private String statusMessage = "";

    public MovementSettingsScreen(Screen parent) {
        super(Text.literal("Movement Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;

        int fieldWidth = 90;
        int fieldHeight = 18;
        int buttonWidth = 110;
        int rowGap = 52;

        int fieldX = centerX - 170;
        int button1X = centerX - 60;
        int button2X = centerX + 60;

        int y = 78;

        startDelayField = new TextFieldWidget(
                this.textRenderer,
                fieldX,
                y,
                fieldWidth,
                fieldHeight,
                Text.literal("")
        );
        startDelayField.setMaxLength(10);
        startDelayField.setText(String.valueOf(MacroConfig.startDelaySeconds));
        this.addDrawableChild(startDelayField);

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Start: " + (MacroConfig.startLeft ? "LEFT" : "RIGHT")),
                button -> {
                    MacroConfig.startLeft = !MacroConfig.startLeft;
                    button.setMessage(Text.literal("Start: " + (MacroConfig.startLeft ? "LEFT" : "RIGHT")));
                }
        ).dimensions(button1X, y, buttonWidth, 18).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Alternate: " + (MacroConfig.alternateSides ? "ON" : "OFF")),
                button -> {
                    MacroConfig.alternateSides = !MacroConfig.alternateSides;
                    button.setMessage(Text.literal("Alternate: " + (MacroConfig.alternateSides ? "ON" : "OFF")));
                }
        ).dimensions(button2X, y, buttonWidth, 18).build());

        y += rowGap;

        sideIntervalField = new TextFieldWidget(
                this.textRenderer,
                fieldX,
                y,
                fieldWidth,
                fieldHeight,
                Text.literal("")
        );
        sideIntervalField.setMaxLength(10);
        sideIntervalField.setText(String.valueOf(MacroConfig.sideIntervalSeconds));
        this.addDrawableChild(sideIntervalField);

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Hold Click: " + (MacroConfig.holdLeftClick ? "ON" : "OFF")),
                button -> {
                    MacroConfig.holdLeftClick = !MacroConfig.holdLeftClick;
                    button.setMessage(Text.literal("Hold Click: " + (MacroConfig.holdLeftClick ? "ON" : "OFF")));
                }
        ).dimensions(button1X, y, buttonWidth, 18).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("W after side: " + (MacroConfig.holdW ? "ON" : "OFF")),
                button -> {
                    MacroConfig.holdW = !MacroConfig.holdW;
                    button.setMessage(Text.literal("W after side: " + (MacroConfig.holdW ? "ON" : "OFF")));
                }
        ).dimensions(button2X, y, buttonWidth, 18).build());

        // NOVY RIADOK POD HOLD CLICK
        y += rowGap;

        holdWAfterSideField = new TextFieldWidget(
                this.textRenderer,
                fieldX,
                y,
                fieldWidth,
                fieldHeight,
                Text.literal("")
        );
        holdWAfterSideField.setMaxLength(10);
        holdWAfterSideField.setText(String.valueOf(MacroConfig.holdWAfterSideSeconds));
        this.addDrawableChild(holdWAfterSideField);

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Hold W Always: " + (MacroConfig.holdWAlways ? "ON" : "OFF")),
                button -> {
                    MacroConfig.holdWAlways = !MacroConfig.holdWAlways;
                    button.setMessage(Text.literal("Hold W Always: " + (MacroConfig.holdWAlways ? "ON" : "OFF")));
                }
        ).dimensions(button2X, y, buttonWidth, 18).build());

        y += 60;

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Save"),
                button -> saveSettings()
        ).dimensions(centerX - 60, y, 50, 18).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Back"),
                button -> close()
        ).dimensions(centerX + 10, y, 60, 18).build());

        setInitialFocus(startDelayField);
    }

    private void saveSettings() {
        try {
            double startDelay = Double.parseDouble(startDelayField.getText().trim());
            double sideInterval = Double.parseDouble(sideIntervalField.getText().trim());
            double holdWAfterSide = Double.parseDouble(holdWAfterSideField.getText().trim());

            if (startDelay < 0) startDelay = 0;
            if (sideInterval < 0.1) sideInterval = 0.1;
            if (holdWAfterSide < 0) holdWAfterSide = 0;

            MacroConfig.startDelaySeconds = startDelay;
            MacroConfig.sideIntervalSeconds = sideInterval;
            MacroConfig.holdWAfterSideSeconds = holdWAfterSide;

            MacroConfig.save();
            statusMessage = "Saved.";
        } catch (NumberFormatException e) {
            statusMessage = "Numbers only!";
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
        int labelX = centerX - 170;
        int y = 66;

        context.drawCenteredTextWithShadow(this.textRenderer, this.title, centerX, 25, 0xFFFFFF);
        context.drawText(this.textRenderer, "Start Delay", labelX, y, 0xFFFFFFFF, false);

        y += 52;
        context.drawText(this.textRenderer, "Side Movement", labelX, y, 0xFFFFFFFF, false);

        y += 52;
        context.drawText(this.textRenderer, "Forward After Side", labelX, y, 0xFFFFFFFF, false);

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