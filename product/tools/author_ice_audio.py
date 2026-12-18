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
ROOT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/arcanaworld/sounds/magic/ice"
# duration, opening/ending pitches, air, body, attack, envelope decay, random seed
CUES = {
    "flurry": (.18, 1480, 878, .22, .29, .003, 4.1, 151),
    "wall": (.48, 689, 170, .36, .22, .008, 2.2, 152),
    "nova": (.49, 1420, 421, .24, .41, .023, 2.9, 153),
    "zero": (.8, 408, 142, .21, .25, .14, 2.0, 154),
    "shatter": (.57, 1561, 124, .60, .25, .002, 3.3, 155),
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
            subprocess.run(["ffmpeg", "-v", "error", "-y", "-fflags", "+bitexact",
                            "-i", str(wav), "-map_metadata", "-1", "-c:a", "libvorbis",
                            "-flags:a", "+bitexact", "-q:a", "3", str(ROOT / f"{name}.ogg")], check=True)
