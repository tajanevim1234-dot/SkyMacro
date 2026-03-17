package skymacro.peststracker;

import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;

public class ChatListener {

    private static String stripFormatting(String text) {
        return text.replaceAll("§[0-9a-fk-or]", "");
    }

    private static final java.util.regex.Pattern PEST_PATTERN =
            java.util.regex.Pattern.compile(
                    "(?:A|([0-9]+)) .*Pest.*Plot - (\\d+)"
            );

    public static void register() {
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            String raw = stripFormatting(message.getString());
            if (raw.isBlank()) return;

            var matcher = PEST_PATTERN.matcher(raw);
            if (matcher.find()) {
                int count = matcher.group(1) == null ? 1 : Integer.parseInt(matcher.group(1));
                int plotNumber = Integer.parseInt(matcher.group(2));

                System.out.println("[PestDebug] Plot " + plotNumber + " count=" + count);
                PestMacro.onPestSpawned(plotNumber, count);
            }
        });
    }
}