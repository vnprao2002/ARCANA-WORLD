package com.arcanaworld.item;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ArcanaIdCardItemTest {

    @Test
    void testBuildCardNbtContainsExpectedMetadata() {
        NbtCompound tag = ArcanaIdCardItem.buildCardNbt("TestHunter", "Hunter Association", "AW-1234-TES", "2026-11-18", "Rank F Initiate");
        assertNotNull(tag);
        assertEquals("TestHunter", tag.getString(ArcanaIdCardItem.NBT_HOLDER));
        assertEquals("Hunter Association", tag.getString(ArcanaIdCardItem.NBT_ORG));
        assertEquals("AW-1234-TES", tag.getString(ArcanaIdCardItem.NBT_SERIAL));
        assertEquals("2026-11-18", tag.getString(ArcanaIdCardItem.NBT_DATE));
        assertEquals("Rank F Initiate", tag.getString(ArcanaIdCardItem.NBT_RANK));
    }

    @Test
    void testTooltipFormattingContainsSoulboundAndIdentityLines() {
        NbtCompound tag = ArcanaIdCardItem.buildCardNbt("Alex", "Hunter Association", "AW-9999-ALE", "2026-11-18", "Rank A Veteran");
        List<Text> tooltips = new ArrayList<>();
        ArcanaIdCardItem.buildTooltipLines(tag, tooltips);

        List<String> rawLines = tooltips.stream().map(Text::getString).toList();

        assertTrue(rawLines.stream().anyMatch(l -> l.contains("Arcana Identification Card")), "Missing card header");
        assertTrue(rawLines.stream().anyMatch(l -> l.contains("Alex")), "Missing cardholder name");
        assertTrue(rawLines.stream().anyMatch(l -> l.contains("Hunter Association")), "Missing organization");
        assertTrue(rawLines.stream().anyMatch(l -> l.contains("AW-9999-ALE")), "Missing serial number");
        assertTrue(rawLines.stream().anyMatch(l -> l.contains("[Soulbound - Bound to Owner]")), "Missing Soulbound marker");
        assertTrue(rawLines.stream().anyMatch(l -> l.contains("Retained upon death")), "Missing death retention rule");
    }

    @Test
    void testTooltipWithDefaultMissingNbt() {
        NbtCompound emptyTag = new NbtCompound();
        List<Text> tooltips = new ArrayList<>();
        ArcanaIdCardItem.buildTooltipLines(emptyTag, tooltips);

        List<String> rawLines = tooltips.stream().map(Text::getString).toList();
        assertTrue(rawLines.stream().anyMatch(l -> l.contains("Unassigned")));
        assertTrue(rawLines.stream().anyMatch(l -> l.contains("Hunter Association")));
        assertTrue(rawLines.stream().anyMatch(l -> l.contains("AW-PENDING")));
    }
}
