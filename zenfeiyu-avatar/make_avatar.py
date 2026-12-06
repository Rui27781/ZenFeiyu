# -*- coding: utf-8 -*-
"""Generate a black-background, blue neon group avatar for ZenFeiyu."""
import os
import numpy as np
from PIL import Image, ImageDraw, ImageFont, ImageFilter

W = H = 1024
FONT_BOLD = r"C:\Windows\Fonts\msyhbd.ttc"   # Microsoft YaHei Bold
MAIN = "ZenFeiyu"
SUB = "二群"

OUT_DIR = os.path.dirname(os.path.abspath(__file__))


def font(size):
    return ImageFont.truetype(FONT_BOLD, size, index=0)


def render_text(text, fnt, tracking=0.0):
    """Render text with optional letter tracking, return tight-cropped L mask."""
    size = fnt.size
    ascent, descent = fnt.getmetrics()
    total_w = sum(fnt.getlength(ch) for ch in text) + tracking * size * max(len(text) - 1, 0)
    pad = size
    tmp = Image.new("L", (int(total_w) + pad * 2, ascent + descent + pad * 2), 0)
    d = ImageDraw.Draw(tmp)
    x = float(pad)
    for ch in text:
        d.text((x, pad + ascent), ch, font=fnt, fill=255, anchor="ls")
        x += fnt.getlength(ch) + tracking * size
    return tmp.crop(tmp.getbbox())


def fit_size(text, target_w, lo=20, hi=400, tracking=0.0):
    best, best_err = lo, 1e9
    while lo <= hi:
        mid = (lo + hi) // 2
        m = render_text(text, font(mid), tracking)
        err = abs(m.width - target_w)
        if err < best_err:
            best, best_err = mid, err
        if m.width < target_w:
            lo = mid + 1
        else:
            hi = mid - 1
    return best


def paste_mask(canvas_mask, crop, cx, top):
    x = int(round(cx - crop.width / 2))
    y = int(round(top))
    canvas_mask.paste(crop, (x, y), crop)
    return (x, y, crop.width, crop.height)


def blurred(mask_img, radius):
    return np.asarray(mask_img.filter(ImageFilter.GaussianBlur(radius)), dtype=np.float32) / 255.0


def screen(canvas, layer):
    return 1.0 - (1.0 - canvas) * (1.0 - np.clip(layer, 0, 1))


def smoothstep(a, b, x):
    t = np.clip((x - a) / (b - a), 0, 1)
    return t * t * (3 - 2 * t)


# ---------------------------------------------------------------- layout
main_size = fit_size(MAIN, 0.775 * W)
main_font = font(main_size)
main_crop = render_text(MAIN, main_font)

sub_size = int(round(main_size * 0.400))
sub_font = font(sub_size)
sub_crop = render_text(SUB, sub_font, tracking=0.30)

gap = int(0.058 * H)
block_h = main_crop.height + gap + sub_crop.height
top0 = (H - block_h) / 2 - 0.020 * H

main_mask = Image.new("L", (W, H), 0)
sx, sy, sw, sh = paste_mask(main_mask, main_crop, W / 2, top0)
sub_top = top0 + main_crop.height + gap
sub_mask = Image.new("L", (W, H), 0)
sub_x, sub_y, sub_w, sub_h = paste_mask(sub_mask, sub_crop, W / 2, sub_top)

# subtitle side rules
rule_mask = Image.new("L", (W, H), 0)
dr = ImageDraw.Draw(rule_mask)
rule_th = max(2, int(round(sub_size * 0.048)))
rule_len = int(round(sub_size * 1.05))
rule_gap = int(round(sub_size * 0.52))
rule_cy = sub_y + sub_h / 2
for sign in (-1, 1):
    x_end = W / 2 + sign * (sub_w / 2 + rule_gap)
    x_start = x_end + sign * rule_len
    dr.rounded_rectangle(
        [min(x_start, x_end), rule_cy - rule_th / 2, max(x_start, x_end), rule_cy + rule_th / 2],
        radius=rule_th / 2, fill=150,
    )

# ---------------------------------------------------------------- background
yy, xx = np.mgrid[0:H, 0:W].astype(np.float32)
nx = (xx - W / 2) / (W / 2)
ny = (yy - H / 2) / (H / 2)

canvas = np.zeros((H, W, 3), dtype=np.float32)

# very subtle blue pool behind the wordmark (stays black at the edges)
rho = np.sqrt(nx ** 2 + ((ny + 0.05) * 1.05) ** 2)
haze = np.exp(-(rho ** 2) * 9.0) * 0.42
canvas += np.array([0.012, 0.055, 0.155], dtype=np.float32)[None, None, :] * haze[..., None]

# ---------------------------------------------------------------- main glow
for radius, color, k in (
    (44, (0.010, 0.045, 0.185), 0.90),
    (22, (0.014, 0.095, 0.380), 0.85),
    (10, (0.090, 0.260, 0.680), 0.70),
    (4, (0.330, 0.580, 0.980), 0.45),
):
    a = blurred(main_mask, radius) * k
    canvas = screen(canvas, a[..., None] * np.array(color, dtype=np.float32)[None, None, :])

# ---------------------------------------------------------------- main fill
mask = np.asarray(main_mask, dtype=np.float32) / 255.0
grad_t = np.clip((yy - sy) / max(sh - 1, 1), 0, 1)
stops = np.array([0.00, 0.34, 0.70, 1.00], dtype=np.float32)
cols = np.array([
    [0.640, 0.880, 1.000],
    [0.380, 0.740, 1.000],
    [0.110, 0.420, 0.980],
    [0.030, 0.190, 0.700],
], dtype=np.float32)
grad = np.stack([np.interp(grad_t, stops, cols[:, c]) for c in range(3)], axis=-1).astype(np.float32)

# top-light sheen: "soft light" caught on the upper part of the letters
sheen = 0.16 * np.exp(-((yy - (sy + sh * 0.14)) / (sh * 0.26)) ** 2)
grad = np.clip(grad + sheen[..., None] * np.array([0.42, 0.70, 1.0], dtype=np.float32), 0, 1)

canvas = canvas * (1 - mask[..., None]) + grad * mask[..., None]

# ---------------------------------------------------------------- subtitle
for radius, color, k in (
    (22, (0.008, 0.060, 0.220), 0.90),
    (9, (0.020, 0.140, 0.460), 0.80),
    (3, (0.140, 0.390, 0.850), 0.50),
):
    a = blurred(sub_mask, radius) * k
    canvas = screen(canvas, a[..., None] * np.array(color, dtype=np.float32)[None, None, :])

la = blurred(rule_mask, 8) * 0.50
canvas = screen(canvas, la[..., None] * np.array([0.03, 0.16, 0.50], dtype=np.float32)[None, None, :])

sm = np.asarray(sub_mask, dtype=np.float32)[..., None] / 255.0
sub_fill = np.array([0.560, 0.820, 1.000], dtype=np.float32)
canvas = canvas * (1 - sm) + sub_fill * sm

rm = np.asarray(rule_mask, dtype=np.float32)[..., None] / 255.0
rule_fill = np.array([0.280, 0.560, 0.930], dtype=np.float32)
canvas = canvas * (1 - rm) + rule_fill * rm

# ---------------------------------------------------------------- finish
rg = np.sqrt(nx ** 2 + ny ** 2) / 1.414
vig = 1.0 - 0.60 * smoothstep(0.26, 1.06, rg)
canvas *= vig[..., None]

rng = np.random.default_rng(11)
canvas += rng.normal(0.0, 0.0028, size=(H, W, 1)).astype(np.float32)

canvas = np.clip(canvas, 0, 1)
base = Image.fromarray((canvas * 255 + 0.5).astype(np.uint8), "RGB")

for tag, s in {"1024": 1024, "512": 512, "256": 256, "128": 128}.items():
    img = base if s == 1024 else base.resize((s, s), Image.LANCZOS)
    img.save(os.path.join(OUT_DIR, f"zenfeiyu-avatar-{tag}.png"))

# ---------------------------------------------------------------- preview mock
panel = Image.new("RGB", (1180, 560), (26, 26, 28))
d = ImageDraw.Draw(panel)
d.text((60, 56), "ZenFeiyu", fill=(210, 210, 216))
for (px, py, s) in ((150, 300, 256), (520, 210, 128), (740, 210, 96)):
    c = base.resize((s, s), Image.LANCZOS)
    m = Image.new("L", (s * 4, s * 4), 0)
    ImageDraw.Draw(m).ellipse((0, 0, s * 4 - 1, s * 4 - 1), fill=255)
    m = m.resize((s, s), Image.LANCZOS)
    panel.paste(c, (int(px - s / 2), int(py - s / 2)), m)
d.text((520, 330), "512 / 128 / 96 px  ·  circle crop", fill=(140, 140, 148))
panel.save(os.path.join(OUT_DIR, "preview-sizes.png"))

print("main font size:", main_size, "sub size:", sub_size)
print("main bbox:", (sx, sy, sw, sh), "sub bbox:", (sub_x, sub_y, sub_w, sub_h))
print("done ->", OUT_DIR)
