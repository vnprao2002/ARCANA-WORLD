package com.arcanaworld.client.gui;

/**
 * Legacy entry-point retained for compatibility; opens the unified {@link ArcanaHubScreen}
 * directly on the Cultivation tab while preserving all shared state.
 */
public final class CultivationScreen extends ArcanaHubScreen {
    public CultivationScreen() {
        super(Tab.CULTIVATION);
    }
}
