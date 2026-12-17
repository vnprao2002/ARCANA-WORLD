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
ROOT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/arcanaworld/sounds/magic/fire"
# duration, opening/ending pitches, air, body, attack, envelope decay, random seed
CUES = {
    "spark_release": (.30, 960, 280, .56, .18, .012, 3.0, 11),
    "spark_impact": (.17, 218, 66, .40, .43, .008, 4.3, 13),
    "vortex_release": (1.13, 96, 158, .42, .28, .10, 1.0, 21),
    "serpent_gather": (.40, 143, 366, .44, .18, .055, .45, 31),
    "serpent_release": (.66, 260, 91, .47, .26, .035, 2.1, 33),
    "serpent_impact": (.44, 142, 49, .48, .29, .010, 2.9, 35),
    "meteor_gather": (1.27, 53, 117, .35, .30, .15, .35, 41),
    "meteor_fall": (.52, 478, 99, .47, .16, .035, .85, 43),
    "meteor_impact": (1.21, 101, 31, .42, .36, .016, 2.5, 45),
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
        if seed == 41:  # Late silence before skyfall.
            envelope *= min(1, (duration - t) / .22)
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
            subprocess.run(["ffmpeg", "-v", "error", "-y", "-fflags", "+bitexact",
                            "-i", str(wav), "-map_metadata", "-1", "-c:a", "libvorbis",
                            "-flags:a", "+bitexact", "-q:a", "3", str(ROOT / f"{name}.ogg")], check=True)
