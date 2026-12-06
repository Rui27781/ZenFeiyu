# -*- coding: utf-8 -*-
"""Black-background blue neon group avatar for the ZenFeiyu group (二群)."""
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
    """Tight-cropped L mask plus the baseline offset inside the crop."""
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
    bbox = tmp.getbbox()
    return tmp.crop(bbox), (pad + ascent) - bbox[1]


def fit_size(text, target_w, lo=20, hi=400, tracking=0.0):
    best, best_err = lo, 1e9
    while lo <= hi:
        mid = (lo + hi) // 2
        m, _ = render_text(text, font(mid), tracking)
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
main_crop, main_baseline = render_text(MAIN, main_font)

sub_size = int(round(main_size * 0.420))
sub_font = font(sub_size)
sub_crop, _ = render_text(SUB, sub_font, tracking=0.30)

gap = int(0.050 * H)
block_h = main_crop.height + gap + sub_crop.height
top0 = (H - block_h) / 2 - 0.008 * H

main_mask = Image.new("L", (W, H), 0)
sx, sy, sw, sh = paste_mask(main_mask, main_crop, W / 2, top0)
sub_mask = Image.new("L", (W, H), 0)
sub_x, sub_y, sub_w, sub_h = paste_mask(sub_mask, sub_crop, W / 2, top0 + main_crop.height + gap)

rule_mask = Image.new("L", (W, H), 0)
dr = ImageDraw.Draw(rule_mask)
rule_th = max(2, int(round(sub_size * 0.048)))
rule_len = int(round(sub_size * 1.05))
rule_gap = int(round(sub_size * 0.55))
rule_cy = sub_y + sub_h / 2
for sign in (-1, 1):
    x_end = W / 2 + sign * (sub_w / 2 + rule_gap)
    x_start = x_end + sign * rule_len
    dr.rounded_rectangle(
        [min(x_start, x_end), rule_cy - rule_th / 2, max(x_start, x_end), rule_cy + rule_th / 2],
        radius=rule_th / 2, fill=160,
    )

yy, xx = np.mgrid[0:H, 0:W].astype(np.float32)
nx = (xx - W / 2) / (W / 2)
ny = (yy - H / 2) / (H / 2)

cap_y = max(main_baseline - 1.0, 1.0)
grad_t = np.clip((yy - sy) / cap_y, 0, 1)

mask = np.asarray(main_mask, dtype=np.float32) / 255.0
sm = np.asarray(sub_mask, dtype=np.float32)[..., None] / 255.0
rm = np.asarray(rule_mask, dtype=np.float32)[..., None] / 255.0


def build(style):
    canvas = np.zeros((H, W, 3), dtype=np.float32)

    # faint blue pool so the black plate still has depth
    rho = np.sqrt(nx ** 2 + ((ny + 0.05) * 1.05) ** 2)
    haze = np.exp(-(rho ** 2) * 6.5) * style["haze"]
    canvas += np.array([0.014, 0.062, 0.170], dtype=np.float32)[None, None, :] * haze[..., None]

    # outer / inner glow rings around the wordmark
    for radius, color, k in style["glow"]:
        a = blurred(main_mask, radius) * k
        canvas = screen(canvas, a[..., None] * np.array(color, dtype=np.float32)[None, None, :])

    stops = np.array(style["stops"], dtype=np.float32)
    cols = np.array(style["cols"], dtype=np.float32)
    grad = np.stack([np.interp(grad_t, stops, cols[:, c]) for c in range(3)], axis=-1).astype(np.float32)

    if style["sheen"] > 0:
        band = np.exp(-((grad_t - 0.10) / 0.22) ** 2) * style["sheen"]
        grad = np.clip(grad + band[..., None] * np.array([0.40, 0.68, 1.0], dtype=np.float32), 0, 1)

    # letters sit on top of their own glow, slightly translucent at the very edge
    canvas = canvas * (1 - mask[..., None]) + grad * mask[..., None]

    for radius, color, k in style["sub_glow"]:
        a = blurred(sub_mask, radius) * k
        canvas = screen(canvas, a[..., None] * np.array(color, dtype=np.float32)[None, None, :])

    la = blurred(rule_mask, 8) * 0.50
    canvas = screen(canvas, la[..., None] * np.array([0.03, 0.16, 0.50], dtype=np.float32)[None, None, :])

    canvas = canvas * (1 - sm) + np.array(style["sub_col"], dtype=np.float32) * sm
    canvas = canvas * (1 - rm) + np.array([0.280, 0.560, 0.930], dtype=np.float32) * rm

    # photographic bloom: lifts only the lit areas
    src = Image.fromarray((np.clip(canvas, 0, 1) * 255).astype(np.uint8), "RGB")
    bloom = np.asarray(src.filter(ImageFilter.GaussianBlur(16)), dtype=np.float32) / 255.0
    canvas = screen(canvas, bloom * style["bloom"])

    rg = np.sqrt(nx ** 2 + ny ** 2) / 1.414
    canvas *= (1.0 - 0.62 * smoothstep(0.24, 1.05, rg))[..., None]

    rng = np.random.default_rng(11)
    canvas += rng.normal(0.0, 0.0060, size=(H, W, 1)).astype(np.float32)

    return Image.fromarray((np.clip(canvas, 0, 1) * 255 + 0.5).astype(np.uint8), "RGB")


styles = {
    "a": {  # smooth neon ramp
        "haze": 0.55,
        "glow": [
            (44, (0.010, 0.048, 0.190), 0.95),
            (22, (0.016, 0.105, 0.400), 0.90),
            (10, (0.095, 0.280, 0.700), 0.72),
            (4, (0.340, 0.600, 0.980), 0.45),
        ],
        "stops": [0.00, 0.40, 0.78, 1.00],
        "cols": [[0.720, 0.905, 1.000],
                 [0.430, 0.780, 1.000],
                 [0.150, 0.480, 1.000],
                 [0.060, 0.280, 0.900]],
        "sheen": 0.0,
        "sub_glow": [(22, (0.008, 0.060, 0.220), 0.90),
                     (9, (0.020, 0.140, 0.460), 0.80),
                     (3, (0.140, 0.390, 0.850), 0.50)],
        "sub_col": [0.560, 0.820, 1.000],
        "bloom": 0.30,
    },
    "b": {  # saturated flat blue with a hot core
        "haze": 0.80,
        "glow": [
            (40, (0.008, 0.052, 0.230), 1.00),
            (18, (0.014, 0.120, 0.480), 0.92),
            (7, (0.080, 0.300, 0.780), 0.65),
        ],
        "stops": [0.00, 0.55, 1.00],
        "cols": [[0.290, 0.640, 1.000],
                 [0.150, 0.470, 1.000],
                 [0.080, 0.330, 0.950]],
        "sheen": 0.16,
        "sub_glow": [(20, (0.008, 0.060, 0.240), 0.95),
                     (8, (0.020, 0.150, 0.500), 0.80)],
        "sub_col": [0.620, 0.845, 1.000],
        "bloom": 0.34,
    },
}

for key, st in styles.items():
    img = build(st)
    for tag, s in {"1024": 1024, "512": 512, "256": 256}.items():
        im = img if s == 1024 else img.resize((s, s), Image.LANCZOS)
        name = f"zenfeiyu-avatar-{tag}.png" if key == "a" else f"zenfeiyu-avatar-B-{tag}.png"
        im.save(os.path.join(OUT_DIR, name))

print("main size", main_size, "sub", sub_size, "bbox", (sx, sy, sw, sh), (sub_x, sub_y, sub_w, sub_h))
