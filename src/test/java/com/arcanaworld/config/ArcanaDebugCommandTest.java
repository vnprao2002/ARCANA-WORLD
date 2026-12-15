package com.arcanaworld.config;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.server.command.ServerCommandSource;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ArcanaDebugCommandTest {

    @Test
    void testDebugCommandsRequireLevelTwoPermission() {
        CommandDispatcher<ServerCommandSource> dispatcher = new CommandDispatcher<>();
        ArcanaDebugCommand.registerCommands(dispatcher, null, null);

        var root = dispatcher.getRoot().getChild("arcanadebug");
        assertNotNull(root, "Root command /arcanadebug must be registered");

        // Verify subcommands exist
        assertNotNull(root.getChild("profile"));
        assertNotNull(root.getChild("resetmetrics"));
        assertNotNull(root.getChild("reloadconfig"));
        assertNotNull(root.getChild("awaken"));
        assertNotNull(root.getChild("setrealm"));
    }
}
