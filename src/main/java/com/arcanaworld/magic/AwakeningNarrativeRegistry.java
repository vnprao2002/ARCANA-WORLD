package com.arcanaworld.magic;

import com.arcanaworld.component.PlayerProgressionData;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Atmospheric, data-driven narrative hint registry for mysterious natural awakening.
 * Provides subtle, poetic, and ambiguous sensations without explicitly naming schools or revealing IDs.
 */
public final class AwakeningNarrativeRegistry {

    private static final Random RNG = new Random();

    // 3+ ambiguous, atmospheric narrative hints per canonical school
    private static final Map<String, List<String>> HINTS = Map.ofEntries(
            Map.entry("fire", List.of(
                    "A sudden fever stirs behind your sternum, leaving a taste like ozone and dry embers on your tongue.",
                    "Your pulse quickens with a restive warmth, as though a dormant furnace just took its first breath.",
                    "Your fingertips prickle with heat; when you inhale, the ambient air feels thin and eager for kindling."
            )),
            Map.entry("water", List.of(
                    "You hear the distant rhythm of subterranean tides beneath your skin, fluid and relentless.",
                    "A deep calm cools your veins, like gentle rain settling upon parched riverbeds.",
                    "The air around you hums with damp pressure; you feel an ancient current pulling at your blood."
            )),
            Map.entry("earth", List.of(
                    "A deep heaviness anchors your marrow, resonant like granite ringing under a heavy hammer.",
                    "The soil beneath your boots seems to echo back your heartbeat, solid and unyielding.",
                    "Your thoughts slow into patient stone; the ground feels less like dirt and more like an old companion."
            )),
            Map.entry("wind", List.of(
                    "A fleeting lightness lifts your hair; for an instant, gravity feels like an afterthought.",
                    "You feel an invisible breeze rushing through your lungs, restless and longing for the open sky.",
                    "A faint whisper rushes past your ears, carrying the scent of distant squalls and endless horizons."
            )),
            Map.entry("plant", List.of(
                    "A sharp scent of damp moss and split bark fills your senses; something green unfurls inside your chest.",
                    "You sense the slow, deliberate pulse of roots drinking in the dark earth beneath you.",
                    "Your skin tingles like sunlit leaves after a spring rain, alive with quiet, persistent growth."
            )),
            Map.entry("lightning", List.of(
                    "A sudden static prickle raises the hair on your arms; the horizon flashes behind your eyelids.",
                    "A sharp, frantic current hums along your nerves, impatient and blindingly swift.",
                    "The taste of copper fills your mouth; every heartbeat feels like an impending thunderstorm."
            )),
            Map.entry("ice", List.of(
                    "A crystalline stillness settles over your breath, sharp and fragile as morning frost.",
                    "Your heart slows to a quiet, glacial rhythm; the world seems to pause under a pale chill.",
                    "A cold clarity washes through your mind, numbing pain and sharpening every edge of the world."
            )),
            Map.entry("metal", List.of(
                    "A resonant chime rings in your teeth, like a tempered blade struck upon an iron anvil.",
                    "You feel a rigid, metallic symmetry settling into your bones, unbending and sharp.",
                    "The scent of cold forged iron clings to your breath; your grip feels firmer than flesh alone should allow."
            )),
            Map.entry("poison", List.of(
                    "A sweet, pungent aroma lingers at the back of your throat, intoxicating and perilous.",
                    "A strange, slow warmth seeps through your veins, vivid and venomous as an uncoiling viper.",
                    "Your senses sharpen to a dangerous clarity; you instinctively recognize the venom in every living thing."
            )),
            Map.entry("light", List.of(
                    "A warm brilliance blooms behind your eyes, illuminating forgotten corners of your mind.",
                    "You feel pierced by an unshadowed radiance, pure and burning away fatigue.",
                    "For a moment, darkness recedes from your vision entirely; your chest feels bright as a lantern flame."
            )),
            Map.entry("shadow", List.of(
                    "The silhouettes of the room seem to lengthen toward you, quiet, inviting and watchful.",
                    "A soft twilight embraces your thoughts; the corners of your vision blur into comforting obscurity.",
                    "You feel a quiet drape falling over your presence, slipping effortlessly between light and dusk."
            )),
            Map.entry("sound", List.of(
                    "An unheard harmonic vibration hums within your eardrums, vibrating like a plucked silver string.",
                    "You perceive the faint acoustics of the walls breathing, resonant and musical.",
                    "A subtle cadence aligns with your breathing; every movement around you produces a ghost of an echo."
            )),
            Map.entry("blood", List.of(
                    "The heavy, crimson rhythm of your own heart drowns out all surrounding noise for three intense beats.",
                    "A surge of vital warmth floods your limbs, fierce, possessive and acutely alive.",
                    "You feel an intimate awareness of every pulse and sinew, bound by an ancient hereditary tide."
            )),
            Map.entry("gravity", List.of(
                    "The world feels abruptly dense and pulled inward, as if the center of the earth were reaching for your chest.",
                    "A crushing weight presses upon your shoulders for an instant, then releases into an eerie equilibrium.",
                    "You feel the subtle distortion of space around your palms, drawing ambient dust into tiny spirals."
            )),
            Map.entry("spatial", List.of(
                    "A sudden vertigo twists your perspective; distances seem to fold and stretch like folded silk.",
                    "For a fraction of a heartbeat, you feel simultaneously standing here and three paces to the left.",
                    "The boundary between your skin and the empty air around you feels impossibly thin and negotiable."
            )),
            Map.entry("chrono", List.of(
                    "A phantom tick echoes in the quiet behind your eyes, slowing the descent of falling dust particles.",
                    "You experience a brief sensation of having lived this exact instant centuries ago.",
                    "The current of time feels less like a river and more like a pool you could disturb with a fingertip."
            )),
            Map.entry("chaos", List.of(
                    "A kaleidoscope of conflicting sensations flashes across your mind, unpredictable and kaleidoscopic.",
                    "Your pulse stutters with erratic electricity; logic feels like a fragile cage about to break.",
                    "A spark of pure, unbridled possibility flares in your soul, refusing to settle into any known shape."
            ))
    );

    private AwakeningNarrativeRegistry() {}

    /**
     * Rolls natural awakening school count based on SSOT 02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md Section 5.1:
     * - 1 school: 96.4%
     * - 2 schools: 2.0%
     * - 3 schools: 1.0%
     * - 4 schools: 0.5%
     * - 5 schools: 0.1%
     */
    public static int rollSchoolCount() {
        double roll = RNG.nextDouble() * 100.0;
        if (roll < 0.1) {
            return 5;
        } else if (roll < 0.6) { // 0.1 + 0.5
            return 4;
        } else if (roll < 1.6) { // 0.6 + 1.0
            return 3;
        } else if (roll < 3.6) { // 1.6 + 2.0
            return 2;
        } else {
            return 1;
        }
    }

    /**
     * Samples distinct canonical schools without duplicates.
     */
    public static List<String> rollAwakenedSchools() {
        int count = rollSchoolCount();
        List<String> pool = new ArrayList<>(PlayerProgressionData.CANONICAL_SCHOOLS);
        Collections.shuffle(pool, RNG);
        return new ArrayList<>(pool.subList(0, Math.min(count, pool.size())));
    }

    /**
     * Generates an atmospheric, ambiguous narrative hint for the player's awakened affinities.
     * Does NOT reveal explicit school names, IDs, or element counts.
     */
    public static String generateNarrativeHint(List<String> schools) {
        if (schools == null || schools.isEmpty()) {
            return "A tranquil stillness settles over your thoughts. Your magical core rests dormant, untouched by elemental storm.";
        }

        if (schools.size() == 1) {
            String school = schools.get(0);
            List<String> candidates = HINTS.getOrDefault(school, List.of("A strange new resonance echoes within your spiritual core."));
            return candidates.get(RNG.nextInt(candidates.size()));
        }

        // Multi-school awakening: blend hints into a composite, mysterious sensation
        String schoolA = schools.get(0);
        String schoolB = schools.get(1);
        List<String> candA = HINTS.getOrDefault(schoolA, List.of("an unfamiliar heat"));
        List<String> candB = HINTS.getOrDefault(schoolB, List.of("a mysterious cool current"));

        String fragmentA = candA.get(RNG.nextInt(candA.size()));
        String fragmentB = candB.get(RNG.nextInt(candB.size()));

        return fragmentA + " Simultaneously, " + Character.toLowerCase(fragmentB.charAt(0)) + fragmentB.substring(1) + " You sense a profound, intertwined duality stirring in your soul.";
    }
}
