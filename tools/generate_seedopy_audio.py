"""
Offline Seedopy English voiceover generator using Kokoro-82M.
Chosen voice: af_heart | Speed: 0.65

Generates compact 24kHz mono OGG Vorbis clips + index.json into
  app/src/main/assets/audio/en/
so ToddlerSoundEngine plays them automatically offline with zero code edits.

Run (from the project root on Windows PowerShell):
  python tools/generate_seedopy_audio.py
"""

import json
import os
import numpy as np
import soundfile as sf

# Compatibility workaround for PyTorch 2.16+ where torch.jit.script was moved
import torch
if not hasattr(torch.jit, "script") and hasattr(torch.jit, "_script"):
    torch.jit.script = torch.jit._script

from kokoro import KPipeline

VOICE = "af_heart"
SPEED = 0.65
SAMPLE_RATE = 24000
PAUSE_MS = 480  # Natural toddler pause for "....." cues
OUT_DIR = os.path.join("app", "src", "main", "assets", "audio", "en")

ALPHABET = [
    ("A", "Apple"), ("B", "Bus"), ("C", "Cat"), ("D", "Duck"),
    ("E", "Elephant"), ("F", "Frog"), ("G", "Grapes"), ("H", "Hat"),
    ("I", "Igloo"), ("J", "Juice"), ("K", "Kite"), ("L", "Leaf"),
    ("M", "Moon"), ("N", "Nest"), ("O", "Octopus"), ("P", "Puppy"),
    ("Q", "Queen"), ("R", "Rainbow"), ("S", "Sun"), ("T", "Train"),
    ("U", "Umbrella"), ("V", "Van"), ("W", "Watermelon"), ("X", "X-ray"),
    ("Y", "Yo-yo"), ("Z", "Zebra"),
]

NUMBERS = ["One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine", "Ten"]

FIRST_WORDS = [
    ("dog", "Dog", "Dog..... Dog says woof! woof!"),
    ("cat", "Cat", "Cat..... Cat says meow!"),
    ("cow", "Cow", "Cow..... Cow says moo!"),
    ("duck", "Duck", "Duck..... Duck says quack! quack!"),
    ("elephant", "Elephant", "Elephant..... Elephant goes toot!"),
    ("frog", "Frog", "Frog..... Frog says ribbit!"),
    ("apple", "Apple", "Apple..... Apple goes crunch!"),
    ("banana", "Banana", "Banana..... Yum! yum!"),
    ("orange", "Orange", "Orange..... Juicy orange!"),
    ("bus", "Bus", "Bus..... Bus goes beep! beep!"),
    ("train", "Train", "Train..... Train goes choo! choo!"),
    ("boat", "Boat", "Boat..... Boat goes splash!"),
    ("sun", "Sun", "Sun..... Bright warm sun!"),
    ("moon", "Moon", "Moon..... Goodnight moon!"),
    ("flower", "Flower", "Flower..... Sniff! sniff!"),
]

COLORS_SHAPES = [
    "Red", "Blue", "Yellow", "Green", "Orange", "Purple",
    "Circle", "Square", "Triangle", "Star", "Heart", "Oval",
]

PEEKABOO_CLIPS = [
    ("peek_lead", "Peekaboo!"),
    ("peek_barn", "Cow says moo!"),
    ("peek_bush", "Little frog!"),
    ("peek_cloud", "Hello sun!"),
    ("peek_box", "Woof woof!"),
    ("peek_leaf", "Quack quack!"),
    ("peek_shell", "Meow!"),
]


def synthesize_segment(pipeline: KPipeline, text: str) -> np.ndarray:
    chunks = []
    for _, _, audio in pipeline(text, voice=VOICE, speed=SPEED):
        if audio is not None and len(audio) > 0:
            chunks.append(np.asarray(audio, dtype=np.float32))
    if not chunks:
        return np.zeros(int(SAMPLE_RATE * 0.2), dtype=np.float32)
    return np.concatenate(chunks)


def synthesize_with_pause(pipeline: KPipeline, text: str, pause_ms: int = PAUSE_MS) -> np.ndarray:
    if "....." not in text:
        return synthesize_segment(pipeline, text)
    parts = [p.strip() for p in text.split(".....") if p.strip()]
    silence = np.zeros(int(SAMPLE_RATE * (pause_ms / 1000.0)), dtype=np.float32)
    pieces = []
    for idx, part in enumerate(parts):
        pieces.append(synthesize_segment(pipeline, part))
        if idx < len(parts) - 1:
            pieces.append(silence)
    return np.concatenate(pieces)


def main() -> None:
    os.makedirs(OUT_DIR, exist_ok=True)
    pipeline = KPipeline(lang_code="a")

    jobs = []
    # 1. A-Z Alphabet (26)
    for letter, word in ALPHABET:
        key_text = f"{letter}..... {letter} is for {word}."
        jobs.append((f"alpha_{letter.lower()}.ogg", key_text))

    # 2. Count 1-10 (10)
    for idx, num_word in enumerate(NUMBERS, start=1):
        jobs.append((f"num_{idx}.ogg", num_word))

    # 3. First Words (15)
    for word_id, _, speech_line in FIRST_WORDS:
        jobs.append((f"word_{word_id}.ogg", speech_line))

    # 4. Colors & Shapes (12)
    for label in COLORS_SHAPES:
        jobs.append((f"cs_{label.lower()}.ogg", label))

    # 5. Tap & Match (45 = 15 x 3)
    for word_id, label, _ in FIRST_WORDS:
        jobs.append((f"match_q_{word_id}.ogg", f"Where is the {label}?"))
        jobs.append((
            f"match_n_{word_id}.ogg",
            f"Oh No! That is not correct. Let's continue looking for {label}.",
        ))
        jobs.append((f"match_c_{word_id}.ogg", f"Yay! You found the {label}!"))

    # 6. Peekaboo Friends (7)
    for file_stem, phrase in PEEKABOO_CLIPS:
        jobs.append((f"{file_stem}.ogg", phrase))

    index = {}
    total = len(jobs)
    for i, (filename, text) in enumerate(jobs, start=1):
        print(f"[{i}/{total}] Generating {filename}: {text}")
        audio = synthesize_with_pause(pipeline, text)
        out_path = os.path.join(OUT_DIR, filename)
        sf.write(out_path, audio, SAMPLE_RATE, format="OGG", subtype="VORBIS")
        index[text.strip().lower()] = filename

    index_path = os.path.join(OUT_DIR, "index.json")
    with open(index_path, "w", encoding="utf-8") as f:
        json.dump(index, f, indent=2, ensure_ascii=False)

    print(f"\nDone! Generated {total} clips + index.json in {OUT_DIR}")


if __name__ == "__main__":
    main()
