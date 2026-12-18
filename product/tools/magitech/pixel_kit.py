"""Shared pure-Python RGBA pixel-art & layered shading helpers for ARCANA WORLD."""
from pathlib import Path
import math
import struct
import zlib


def hex_rgb(value: str) -> tuple[int, int, int]:
    value = value.lstrip('#')
    return int(value[0:2], 16), int(value[2:4], 16), int(value[4:6], 16)


def clamp_byte(v: float) -> int:
    return max(0, min(255, int(round(v))))


def mix_rgb(a: tuple[int, int, int], b: tuple[int, int, int], t: float) -> tuple[int, int, int]:
    t = max(0.0, min(1.0, t))
    return (
        clamp_byte(a[0] + (b[0] - a[0]) * t),
        clamp_byte(a[1] + (b[1] - a[1]) * t),
        clamp_byte(a[2] + (b[2] - a[2]) * t),
    )


class Canvas:
    def __init__(self, width: int, height: int):
        self.w = width
        self.h = height
        self.px = [[(0, 0, 0, 0)] * width for _ in range(height)]

    def in_bounds(self, x: int, y: int) -> bool:
        return 0 <= x < self.w and 0 <= y < self.h

    def get(self, x: int, y: int) -> tuple[int, int, int, int]:
        return self.px[y][x] if self.in_bounds(x, y) else (0, 0, 0, 0)

    def put(self, x: int, y: int, rgba: tuple[int, int, int, int]):
        if self.in_bounds(x, y):
            self.px[y][x] = rgba

    def blend(self, x: int, y: int, rgba: tuple[int, int, int, int]):
        if not self.in_bounds(x, y) or rgba[3] <= 0:
            return
        sr, sg, sb, sa = rgba
        if sa >= 255:
            self.px[y][x] = (sr, sg, sb, 255)
            return
        dr, dg, db, da = self.px[y][x]
        fa = sa / 255.0
        ba = da / 255.0
        out_a = fa + ba * (1.0 - fa)
        if out_a <= 1e-6:
            return
        r = (sr * fa + dr * ba * (1.0 - fa)) / out_a
        g = (sg * fa + dg * ba * (1.0 - fa)) / out_a
        b = (sb * fa + db * ba * (1.0 - fa)) / out_a
        self.px[y][x] = (clamp_byte(r), clamp_byte(g), clamp_byte(b), clamp_byte(out_a * 255.0))

    def add_glow(self, x: int, y: int, rgb: tuple[int, int, int], alpha: float):
        if not self.in_bounds(x, y) or alpha <= 0.0:
            return
        dr, dg, db, da = self.px[y][x]
        if da == 0:
            self.px[y][x] = (rgb[0], rgb[1], rgb[2], clamp_byte(alpha * 255.0))
            return
        r = min(255.0, dr + rgb[0] * alpha)
        g = min(255.0, dg + rgb[1] * alpha)
        b = min(255.0, db + rgb[2] * alpha)
        a = min(255.0, max(da, alpha * 255.0))
        self.px[y][x] = (clamp_byte(r), clamp_byte(g), clamp_byte(b), clamp_byte(a))

    def rect(self, x: int, y: int, w: int, h: int, rgba: tuple[int, int, int, int]):
        for py in range(y, y + h):
            for px in range(x, x + w):
                self.blend(px, py, rgba)

    def bevel_box(
        self,
        x: int,
        y: int,
        w: int,
        h: int,
        fill: tuple[int, int, int, int],
        hi: tuple[int, int, int, int],
        lo: tuple[int, int, int, int],
        outline: tuple[int, int, int, int] | None = None,
        cut_corners: bool = True,
    ):
        for py in range(y, y + h):
            for px in range(x, x + w):
                corner = (px in (x, x + w - 1)) and (py in (y, y + h - 1))
                if cut_corners and corner:
                    continue
                if outline is not None and (px == x or px == x + w - 1 or py == y or py == y + h - 1):
                    self.blend(px, py, outline)
                elif px == x + (1 if outline else 0) or py == y + (1 if outline else 0):
                    self.blend(px, py, hi)
                elif px == x + w - 1 - (1 if outline else 0) or py == y + h - 1 - (1 if outline else 0):
                    self.blend(px, py, lo)
                else:
                    self.blend(px, py, fill)

    def glow_circle(self, cx: float, cy: float, radius: float, rgb: tuple[int, int, int], strength: float = 0.6, power: float = 1.8):
        r_int = int(math.ceil(radius))
        for py in range(max(0, int(cy) - r_int), min(self.h, int(cy) + r_int + 1)):
            for px in range(max(0, int(cx) - r_int), min(self.w, int(cx) + r_int + 1)):
                d = math.hypot(px - cx, py - cy) / max(0.5, radius)
                if d < 1.0:
                    self.add_glow(px, py, rgb, strength * ((1.0 - d) ** power))

    def ring(self, cx: float, cy: float, radius: float, thickness: float, rgba: tuple[int, int, int, int]):
        for py in range(self.h):
            for px in range(self.w):
                d = abs(math.hypot(px - cx, py - cy) - radius)
                if d <= thickness:
                    cov = 1.0 if d <= thickness * 0.55 else max(0.0, 1.0 - (d - thickness * 0.55) / max(0.2, thickness * 0.45))
                    self.blend(px, py, (rgba[0], rgba[1], rgba[2], clamp_byte(rgba[3] * cov)))

    def composite(self, other: 'Canvas', ox: int = 0, oy: int = 0):
        for py in range(other.h):
            for px in range(other.w):
                c = other.px[py][px]
                if c[3] > 0:
                    self.blend(ox + px, oy + py, c)

    def save_png(self, path: Path):
        def chunk(kind: bytes, data: bytes) -> bytes:
            return struct.pack('>I', len(data)) + kind + data + struct.pack('>I', zlib.crc32(kind + data) & 0xffffffff)

        rows = b''.join(b'\0' + bytes(c for pixel in row for c in pixel) for row in self.px)
        png = (
            b'\x89PNG\r\n\x1a\n'
            + chunk(b'IHDR', struct.pack('>IIBBBBB', self.w, self.h, 8, 6, 0, 0, 0))
            + chunk(b'IDAT', zlib.compress(rows, 9))
            + chunk(b'IEND', b'')
        )
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes(png)


class MaskBuffer:
    """Rasterizes vector primitives into layered depth tags ('dark', 'main', 'light') before cel-shading."""
    def __init__(self, width: int = 32, height: int = 32):
        self.w = width
        self.h = height
        self.tags = [[None] * width for _ in range(height)]

    def mark(self, x: int, y: int, tag: str):
        if 0 <= x < self.w and 0 <= y < self.h:
            prev = self.tags[y][x]
            # Preserve highlight > main > dark priority
            order = {'dark': 1, 'main': 2, 'light': 3}
            if prev is None or order.get(tag, 0) >= order.get(prev, 0):
                self.tags[y][x] = tag

    def line(self, points: list[tuple[float, float]], width: int = 2, tag: str = 'main'):
        r = max(0.45, width * 0.5)
        for (x1, y1), (x2, y2) in zip(points, points[1:]):
            steps = max(int(math.hypot(x2 - x1, y2 - y1) * 2.5), 1)
            for i in range(steps + 1):
                fx = x1 + (x2 - x1) * i / steps
                fy = y1 + (y2 - y1) * i / steps
                ri = int(math.ceil(r))
                for dy in range(-ri, ri + 1):
                    for dx in range(-ri, ri + 1):
                        px, py = round(fx + dx), round(fy + dy)
                        if math.hypot(px - fx, py - fy) <= r:
                            self.mark(px, py, tag)

    def ring(self, cx: float, cy: float, radius: float, thickness: float = 1.1, tag: str = 'main'):
        for py in range(self.h):
            for px in range(self.w):
                if abs(math.hypot(px - cx, py - cy) - radius) <= thickness:
                    self.mark(px, py, tag)

    def disc(self, cx: float, cy: float, radius: float, tag: str = 'main'):
        for py in range(self.h):
            for px in range(self.w):
                if math.hypot(px - cx, py - cy) <= radius:
                    self.mark(px, py, tag)

    def polygon(self, points: list[tuple[float, float]], tag: str = 'main'):
        for y in range(self.h):
            for x in range(self.w):
                inside = False
                for (ax, ay), (bx, by) in zip(points, points[1:] + points[:1]):
                    if (ay > y) != (by > y) and x < (bx - ax) * (y - ay) / (by - ay) + ax:
                        inside = not inside
                if inside:
                    self.mark(x, y, tag)

    def shade_onto(
        self,
        canvas: Canvas,
        shadow_rgb: tuple[int, int, int],
        main_rgb: tuple[int, int, int],
        light_rgb: tuple[int, int, int],
        core_rgb: tuple[int, int, int],
        outline_rgb: tuple[int, int, int] = (11, 14, 20),
    ):
        # 1) Soft drop shadow offset (+1, +1)
        for y in range(self.h):
            for x in range(self.w):
                if self.tags[y][x] is not None:
                    canvas.blend(x + 1, y + 1, (outline_rgb[0], outline_rgb[1], outline_rgb[2], 145))
        # 2) Crisp 4-neighbor dark outline so the motif pops off the recessed frame
        for y in range(self.h):
            for x in range(self.w):
                if self.tags[y][x] is not None:
                    continue
                if any(
                    0 <= x + dx < self.w and 0 <= y + dy < self.h and self.tags[y + dy][x + dx] is not None
                    for dx, dy in ((-1, 0), (1, 0), (0, -1), (0, 1))
                ):
                    canvas.blend(x, y, (outline_rgb[0], outline_rgb[1], outline_rgb[2], 235))
        # 3) Directional top-left cel shading + core brilliance
        for y in range(self.h):
            for x in range(self.w):
                tag = self.tags[y][x]
                if tag is None:
                    continue
                tl_empty = (x == 0 or self.tags[y][x - 1] is None) or (y == 0 or self.tags[y - 1][x] is None)
                br_empty = (x == self.w - 1 or self.tags[y][x + 1] is None) or (y == self.h - 1 or self.tags[y + 1][x] is None)
                interior = not tl_empty and not br_empty
                if tag == 'light':
                    rgb = core_rgb if interior else light_rgb
                elif tag == 'dark':
                    rgb = shadow_rgb
                else:
                    if tl_empty and not br_empty:
                        rgb = light_rgb
                    elif br_empty and not tl_empty:
                        rgb = shadow_rgb
                    elif interior:
                        # Subtle top-left-to-bottom-right gradient inside thicker strokes
                        t = ((self.w - x) + (self.h - y)) / (2.0 * self.w)
                        rgb = mix_rgb(main_rgb, light_rgb, max(0.0, (t - 0.35) * 0.85))
                    else:
                        rgb = main_rgb
                canvas.blend(x, y, (*rgb, 255))
