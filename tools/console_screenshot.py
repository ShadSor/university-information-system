"""Рендер окна терминала с текстом лога.

Берёт текстовый лог, снятый при запуске команды (docs/screenshots/*-output.txt),
и рисует его в виде окна терминала: build.png (сборка Maven) и run.png
(выполнение программы).

Пример:
    python tools/console_screenshot.py build-output.txt build.png \
        --command "mvn -B -ntp clean package" --title "Maven — сборка проекта"
"""

from __future__ import annotations

import argparse
import os

from PIL import Image, ImageDraw, ImageFont

FONT_REGULAR = r"C:\Windows\Fonts\consola.ttf"
FONT_BOLD = r"C:\Windows\Fonts\consolab.ttf"

BG = (12, 12, 12)
BAR = (32, 32, 32)
BORDER = (60, 60, 60)
TEXT = (212, 212, 212)
PROMPT = (41, 184, 219)
COMMAND = (255, 255, 255)
SUCCESS = (78, 201, 176)
ERROR = (244, 135, 113)
DIM = (128, 128, 128)


def color_for(line: str) -> tuple[int, int, int]:
    if "BUILD SUCCESS" in line or "Tests run: 8, Failures: 0" in line:
        return SUCCESS
    if "BUILD FAILURE" in line or "ERROR" in line or "FAIL" in line:
        return ERROR
    if line.startswith("[INFO] ---") or line.startswith("[INFO] Building"):
        return DIM
    return TEXT


def render(log_path: str, out_path: str, command: str, title: str,
           font_size: int = 15) -> None:
    with open(log_path, encoding="utf-8") as source:
        lines = [line.rstrip("\n") for line in source]
    while lines and not lines[-1].strip():
        lines.pop()

    font = ImageFont.truetype(FONT_REGULAR, font_size)
    bold = ImageFont.truetype(FONT_BOLD, font_size)
    line_height = int(font_size * 1.62)
    pad = 18
    bar_height = 36

    command_line = f"PS C:\\...\\university-information-system> {command}"
    all_lines = [command_line] + lines
    text_width = max(font.getlength(line) for line in all_lines)
    width = int(text_width) + 2 * pad + 2
    height = bar_height + pad * 2 + line_height * len(all_lines)

    image = Image.new("RGB", (width + 2, height + 2), BG)
    draw = ImageDraw.Draw(image)
    draw.rounded_rectangle((0, 0, width + 1, height + 1), radius=10, fill=BG, outline=BORDER)

    draw.rectangle((0, 0, width, bar_height), fill=BAR)
    draw.text((pad, 9), title, font=font, fill=TEXT)
    for index, glyph in enumerate(("\u2014", "\u25a1", "\u00d7")):
        draw.text((width - pad - 14 - index * 34, 8), glyph, font=font, fill=TEXT)

    y = bar_height + pad
    draw.text((pad, y), "PS", font=bold, fill=PROMPT)
    draw.text((pad + font.getlength("PS "), y), command_line[3:], font=bold, fill=COMMAND)
    y += line_height

    for line in lines:
        draw.text((pad, y), line, font=font, fill=color_for(line))
        y += line_height

    draw.rectangle((pad, y + 2, pad + 8, y + 2 + font_size), fill=TEXT)
    os.makedirs(os.path.dirname(out_path) or ".", exist_ok=True)
    image.save(out_path, "PNG")


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("log")
    parser.add_argument("output")
    parser.add_argument("--command", required=True)
    parser.add_argument("--title", required=True)
    parser.add_argument("--font-size", type=int, default=15)
    args = parser.parse_args()
    render(args.log, args.output, args.command, args.title, args.font_size)


if __name__ == "__main__":
    main()
