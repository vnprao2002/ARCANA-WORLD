package com.arcanaworld.client.gui;

/**
 * Legacy entry-point retained for compatibility; opens the unified {@link ArcanaHubScreen}
 * directly on the Skills tab while preserving all shared state.
 */
public final class SkillSelectionScreen extends ArcanaHubScreen {
    public SkillSelectionScreen() {
        super(Tab.SKILLS);
    }
}
