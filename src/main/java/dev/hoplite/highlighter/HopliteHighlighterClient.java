package dev.hoplite.highlighter;

import net.fabricmc.api.ClientModInitializer;

public final class HopliteHighlighterClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HighlighterConfig.load();
    }
}
