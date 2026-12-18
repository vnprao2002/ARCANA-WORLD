"""Generate original mono positional spell cues (Python standard library and FFmpeg)."""
from pathlib import Path
import math
import random
import struct
import subprocess
import wave
from tempfile import TemporaryDirectory

RATE = 24000
TAU = math.tau
ROOT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/arcanaworld/sounds/magic"
# duration, opening/ending pitches, air, body, attack, envelope decay, random seed
CUES = {
    "earth/pebble": (0.21, 196, 92, 0.39, 0.51, 0.004, 4.9, 173),
    "earth/wall": (0.57, 128, 55, 0.5, 0.27, 0.032, 3.4, 174),
    "earth/spikes": (0.16, 188, 61, 0.55, 0.42, 0.004, 4.1, 175),
    "earth/fracture": (1.0, 85, 29, 0.48, 0.56, 0.027, 1.9, 176),
    "wind/razor": (0.27, 1030, 449, 0.65, 0.24, 0.009, 3.9, 181),
    "wind/dash": (0.36, 865, 215, 0.54, 0.21, 0.018, 2.6, 182),
    "wind/typhoon": (0.86, 235, 405, 0.58, 0.23, 0.11, 1.4, 183),
    "wind/tempest": (1.4, 390, 270, 0.66, 0.18, 0.15, 0.88, 184),
    "plant/dart": (0.18, 590, 290, 0.49, 0.17, 0.004, 4.2, 191),
    "plant/root": (0.4, 224, 444, 0.32, 0.36, 0.028, 3.0, 192),
    "plant/bramble": (0.69, 435, 306, 0.52, 0.31, 0.08, 1.73, 193),
    "plant/grove": (1.18, 129, 286, 0.35, 0.43, 0.14, 1.54, 194),
    "plant/life": (0.28, 398, 879, 0.16, 0.31, 0.029, 3.1, 195),
}


def pcm(cue):
    duration, start, end, air, body, attack, decay, seed = cue
    rand = random.Random(seed)
    phase = smooth = last = 0.0
    samples = bytearray()
    for i in range(int(duration * RATE)):
        t = i / RATE
        u = t / duration
        phase += TAU / RATE * start * (end / start) ** u
        noise = rand.uniform(-1, 1)
        smooth += .16 * (noise - smooth)
        hiss = .44 * (noise - last) + .76 * smooth
        last = noise
        envelope = min(1, t / attack) * min(1, (duration - t) / .05) * math.exp(-decay * u)
        tremolo = .75 + .25 * math.sin(TAU * (7 * t + 3.4 * t * t))
        tone = .74 * math.sin(phase) + .18 * math.sin(phase * 1.51)
        sample = envelope * (air * hiss * tremolo + body * tone)
        samples += struct.pack("<h", round(32767 * max(-1, min(1, sample))))
    return samples


if __name__ == "__main__":
    ROOT.mkdir(parents=True, exist_ok=True)
    with TemporaryDirectory() as tmp:
        wav = Path(tmp) / "cue.wav"
        for name, cue in CUES.items():
            with wave.open(str(wav), "wb") as out:
                out.setparams((1, 2, RATE, 0, "NONE", "not compressed"))
                out.writeframes(pcm(cue))
            (ROOT / name).parent.mkdir(parents=True, exist_ok=True)
            subprocess.run(["ffmpeg", "-v", "error", "-y", "-fflags", "+bitexact",
                            "-i", str(wav), "-map_metadata", "-1", "-c:a", "libvorbis",
                            "-flags:a", "+bitexact", "-q:a", "3", str(ROOT / f"{name}.ogg")], check=True)
