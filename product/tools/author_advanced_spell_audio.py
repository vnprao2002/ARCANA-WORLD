"""Regenerate the original positional cues for the remaining ten ARCANA families.

Run from any directory with Python 3.9+ and FFmpeg (libvorbis + ffprobe) installed.
No samples or external source files are required. Output is mono for spatial playback.
"""
from argparse import ArgumentParser
import json
import math
from pathlib import Path
import random
import struct
import subprocess
from tempfile import TemporaryDirectory
import wave

RATE = 24000
TAU = math.tau
ASSETS = Path(__file__).resolve().parents[1] / "src/main/resources/assets/arcanaworld"
OUTPUT = ASSETS / "sounds/magic/authored"

# duration seconds, pitch start/end Hz, air, body, attack seconds, decay, noise seed
CUES = {
    "metal_shrapnel_needle": (0.23, 1770, 641, 0.31, 0.44, 0.003, 5.7, 241),
    "metal_magnetic_grasp": (0.64, 329, 187, 0.13, 0.6, 0.09, 2.5, 242),
    "metal_sword_storm": (1.12, 593, 357, 0.33, 0.34, 0.15, 1.23, 243),
    "metal_colossus_aegis": (0.95, 154, 36, 0.32, 0.65, 0.006, 2.16, 244),
    "poison_acid_spit": (0.31, 482, 206, 0.53, 0.23, 0.013, 3.82, 247),
    "poison_miasma_veil": (1.1, 393, 138, 0.77, 0.08, 0.15, 1.32, 249),
    "poison_epidemic_burst": (0.51, 342, 93, 0.33, 0.57, 0.024, 2.86, 250),
    "poison_plague_deluge": (1.38, 253, 181, 0.77, 0.16, 0.14, 0.94, 251),
    "light_beam_lance": (0.27, 1029, 1690, 0.13, 0.42, 0.008, 3.16, 211),
    "light_purifying_bloom": (0.68, 392, 587, 0.14, 0.43, 0.075, 1.34, 212),
    "light_solar_flare": (0.6, 630, 279, 0.31, 0.39, 0.039, 2.39, 213),
    "light_divine_retribution": (1.18, 137, 303, 0.18, 0.56, 0.104, 1.18, 214),
    "shadow_dagger_strike": (0.23, 510, 142, 0.43, 0.24, 0.005, 3.84, 221),
    "shadow_grave_grasp": (0.51, 121, 55, 0.35, 0.3, 0.058, 2.2, 222),
    "shadow_mirage_slash": (0.19, 722, 249, 0.39, 0.21, 0.012, 3.45, 223),
    "shadow_eclipse_annihilation": (0.71, 192, 78, 0.56, 0.26, 0.081, 1.51, 224),
    "sound_ripple_dart": (0.21, 914, 448, 0.32, 0.56, 0.006, 3.8, 35981),
    "sound_barrier_wall": (0.61, 132, 94, 0.12, 0.42, 0.039, 2.6, 14731),
    "sound_resonance_shatter": (0.42, 583, 799, 0.55, 0.36, 0.028, 3.4, 84231),
    "sound_cacophony_ruin": (0.98, 187, 55, 0.22, 0.62, 0.058, 2.3, 11903),
    "blood_spike_lance": (0.28, 294, 92, 0.28, 0.45, 0.014, 3.1, 67103),
    "blood_tether_curse": (0.52, 223, 133, 0.18, 0.47, 0.051, 2.85, 49033),
    "blood_boiling_surge": (0.67, 101, 175, 0.59, 0.22, 0.068, 2.45, 28159),
    "blood_crimson_dragon": (1.16, 149, 42, 0.36, 0.63, 0.035, 2.7, 73757),
    "gravity_pulse_blast": (0.31, 168, 51, 0.41, 0.49, 0.005, 4.1, 233),
    "gravity_zero_field": (0.62, 86, 371, 0.24, 0.46, 0.052, 2.4, 234),
    "gravity_singularity_pull": (0.81, 429, 64, 0.53, 0.28, 0.081, 1.8, 235),
    "gravity_event_horizon": (0.97, 123, 31, 0.46, 0.52, 0.048, 2.2, 236),
    "spatial_rift_blade": (0.26, 1351, 480, 0.63, 0.22, 0.003, 3.5, 241),
    "spatial_swap_matrix": (0.29, 794, 223, 0.29, 0.47, 0.009, 3.2, 242),
    "spatial_gate_barrage": (0.23, 494, 1082, 0.31, 0.34, 0.01, 4.0, 243),
    "spatial_reality_severance": (1.04, 852, 70, 0.5, 0.37, 0.072, 2.5, 244),
    "chrono_velocity_arrow": (0.24, 487, 1320, 0.23, 0.33, 0.008, 4.1, 232),
    "chrono_deceleration_zone": (0.78, 725, 292, 0.16, 0.42, 0.026, 2.2, 241),
    "chrono_paradox_reversal": (0.58, 263, 995, 0.27, 0.3, 0.084, 1.7, 257),
    "chrono_absolute_stasis": (1.18, 151, 61, 0.18, 0.47, 0.076, 2.6, 271),
    "chaos_entropy_bolt": (0.26, 1136, 203, 0.38, 0.19, 0.006, 3.7, 297),
    "chaos_rift_trap": (0.35, 667, 131, 0.34, 0.32, 0.017, 3.9, 311),
    "chaos_entropy_nova": (0.62, 336, 86, 0.48, 0.36, 0.008, 3.0, 336),
    "chaos_genesis_collapse": (1.45, 112, 30, 0.36, 0.53, 0.132, 1.3, 352),
}


def pcm(name, cue):
    duration, start, end, air, body, attack, decay, seed = cue
    family = name.split("_", 1)[0]
    rng = random.Random(seed)
    phase = slow = previous = 0.0
    samples = bytearray()
    for i in range(int(duration * RATE)):
        seconds = i / RATE
        u = seconds / duration
        frequency = start * (end / start) ** u
        noise = rng.uniform(-1.0, 1.0)
        slow += .095 * (noise - slow)
        edge = noise - previous
        previous = noise
        wobble = math.sin(TAU * (7 * seconds + 4 * seconds * seconds))
        phase += TAU * frequency * (1 + .025 * wobble) / RATE
        harmonic = .77 * math.sin(phase) + .18 * math.sin(phase * 1.51)
        texture = .38 * edge + .64 * slow
        accent = 1.0

        if family == "metal":
            harmonic += .23 * math.sin(phase * 2.72) * math.exp(-4 * u)
            texture *= .62 + .38 * math.sin(TAU * 31 * seconds) ** 2
        elif family == "poison":
            bubble = .36 + .64 * math.sin(TAU * (16 * seconds + 9 * seconds ** 2)) ** 4
            harmonic *= bubble
            texture = .18 * edge + 1.4 * slow * bubble
        elif family == "light":
            harmonic = .67 * math.sin(phase) + .31 * math.sin(2 * phase) + .13 * math.sin(3 * phase)
            texture *= .45
        elif family == "shadow":
            harmonic *= .55 + .45 * math.sin(TAU * 4.4 * seconds)
            texture = 1.5 * slow + .19 * edge * math.exp(-4 * u)
        elif family == "sound":
            harmonic = .78 * math.sin(phase + .36 * math.sin(phase * 1.87)) + .21 * math.sin(phase * 1.06)
            texture *= .59 + .41 * math.sin(TAU * 6 * seconds) ** 2
        elif family == "blood":
            harmonic = .83 * math.sin(phase) + .31 * math.sin(.5 * phase)
            accent = .55 + .45 * math.sin(TAU * 3.6 * seconds) ** 4
            texture = 1.5 * slow
        elif family == "gravity":
            harmonic += .35 * math.sin(.5 * phase) * math.sin(TAU * 5 * seconds)
            texture = .10 * edge + 1.68 * slow
        elif family == "spatial":
            accent = .38 + .62 * math.sin(TAU * (12 * seconds + 9 * seconds ** 2)) ** 6
            harmonic += .23 * math.sin(phase * 2.16)
        elif family == "chrono":
            tick = (seconds * (12 + 3 * u)) % 1
            tick_gate = math.exp(-13 * tick)
            harmonic = .68 * math.sin(phase) + .34 * tick_gate * math.sin(phase * 2.0)
            texture = .21 * edge + 1.2 * tick_gate * slow
        elif family == "chaos":
            offset = math.sin(TAU * (13 * seconds + 4 * seconds ** 2))
            harmonic = math.sin(phase + 1.16 * offset + .41 * math.sin(3.17 * phase))
            accent = .54 + .46 * math.sin(TAU * (24 * seconds - 3 * seconds ** 2)) ** 2

        envelope = min(1, seconds / attack) * min(1, (duration - seconds) / .043) * math.exp(-decay * u)
        value = .85 * envelope * accent * (air * texture + body * harmonic)
        samples += struct.pack("<h", round(32767 * max(-1, min(1, value))))
    return samples


def update_sounds_json():
    path = ASSETS / "sounds.json"
    original = path.read_text(encoding="utf-8")
    existing = json.loads(original)
    additions = []
    for name in CUES:
        event = "skill.authored." + name
        expected = {"sounds": [{"name": "arcanaworld:magic/authored/" + name, "stream": False}]}
        if event in existing:
            if existing[event] != expected:
                raise ValueError(f"Existing sound mapping differs: {event}")
            continue
        additions.append(f"  {json.dumps(event)}: {json.dumps(expected, separators=(',', ':'))}")
    if additions:
        body = original.rstrip()[:-1].rstrip()
        path.write_text(body + ("," if existing else "") + "\n" + ",\n".join(additions) + "\n}\n",
                        encoding="utf-8")


def generate():
    OUTPUT.mkdir(parents=True, exist_ok=True)
    with TemporaryDirectory() as tmp:
        wav = Path(tmp) / "cue.wav"
        for name, cue in CUES.items():
            with wave.open(str(wav), "wb") as out:
                out.setparams((1, 2, RATE, 0, "NONE", "not compressed"))
                out.writeframes(pcm(name, cue))
            subprocess.run(["ffmpeg", "-v", "error", "-y", "-fflags", "+bitexact", "-i", str(wav),
                            "-map_metadata", "-1", "-c:a", "libvorbis", "-flags:a", "+bitexact", "-q:a", "3",
                            str(OUTPUT / f"{name}.ogg")], check=True)
    update_sounds_json()


def verify():
    events = json.loads((ASSETS / "sounds.json").read_text(encoding="utf-8"))
    for name, cue in CUES.items():
        path = OUTPUT / f"{name}.ogg"
        probe = subprocess.run(["ffprobe", "-v", "error", "-show_entries",
                                "stream=codec_name,channels,sample_rate,duration", "-of", "json", str(path)],
                               check=True, capture_output=True, text=True)
        streams = json.loads(probe.stdout)["streams"]
        if (len(streams) != 1 or streams[0]["codec_name"] != "vorbis" or streams[0]["channels"] != 1
                or int(streams[0]["sample_rate"]) != RATE or abs(float(streams[0]["duration"]) - cue[0]) > .004):
            raise ValueError(f"Invalid positional audio file: {path}")
        waveform = subprocess.run(["ffmpeg", "-v", "error", "-xerror", "-i", str(path),
                                   "-f", "s16le", "-acodec", "pcm_s16le", "-"],
                                  check=True, capture_output=True).stdout
        if not waveform.strip(b"\0"):
            raise ValueError(f"Empty or silent cue: {path}")
        if events.get("skill.authored." + name) != {"sounds": [
                {"name": "arcanaworld:magic/authored/" + name, "stream": False}]}:
            raise ValueError(f"Missing or wrong sound event: {name}")
    print(f"Decoded {len(CUES)} mono Vorbis cues and checked their sound registrations.")


if __name__ == "__main__":
    parser = ArgumentParser(description=__doc__)
    parser.add_argument("--verify", action="store_true", help="Only decode and verify the checked-in resources.")
    args = parser.parse_args()
    if not args.verify:
        generate()
    verify()
