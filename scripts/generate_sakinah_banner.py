from pathlib import Path
import math
from PIL import Image, ImageDraw, ImageFilter, ImageFont

ROOT = Path(__file__).resolve().parent.parent
BRAND_ICON = ROOT / "core" / "ui" / "src" / "main" / "res" / "drawable" / "sakinah_brand_icon.png"
WEB_ICON = ROOT / "website" / "assets" / "icon.png"
IC_BG = ROOT / "app" / "src" / "main" / "res" / "drawable" / "ic_launcher_background.png"
IC_FG = ROOT / "app" / "src" / "main" / "res" / "drawable" / "ic_launcher_foreground.png"
IC_MONO = ROOT / "app" / "src" / "main" / "res" / "drawable" / "ic_launcher_monochrome.png"
OUT_BANNER = ROOT / "docs" / "images" / "sakinah-v2-hero-banner.png"
WEB_BANNER = ROOT / "website" / "assets" / "sakinah-v2-hero-banner.png"
FONT_DIR = ROOT / "core" / "ui" / "src" / "main" / "res" / "font"


def load_font(name: str, size: int) -> ImageFont.FreeTypeFont:
    for p in [FONT_DIR / name, Path("C:/Windows/Fonts/segoeuib.ttf"), Path("C:/Windows/Fonts/segoeui.ttf")]:
        if p.exists():
            return ImageFont.truetype(str(p), size)
    return ImageFont.load_default()


def draw_star_rosette(draw: ImageDraw.ImageDraw, cx: float, cy: float, r: float, outline: tuple, width: int = 2, fill: tuple | None = None):
    pts1, pts2 = [], []
    for i in range(4):
        a1 = math.radians(i * 90)
        a2 = math.radians(i * 90 + 45)
        pts1.append((cx + r * math.cos(a1), cy + r * math.sin(a1)))
        pts2.append((cx + r * math.cos(a2), cy + r * math.sin(a2)))
    if fill:
        draw.polygon(pts1, fill=fill)
        draw.polygon(pts2, fill=fill)
    draw.polygon(pts1, outline=outline, width=width)
    draw.polygon(pts2, outline=outline, width=width)


def build_ogive_arch_points(cx: float, apex_y: float, spring_y: float, bottom_y: float, half_w: float) -> list[tuple[float, float]]:
    """
    True two-centered pointed Islamic ogive arch:
    Right arc is centered at (cx - offset, spring_y) with radius R = half_w + offset,
    intersecting x = cx cleanly at apex_y with zero flat segments or shoulder kinks.
    """
    h = spring_y - apex_y
    # Solve R^2 = offset^2 + h^2 where offset = R - half_w  =>  R = (half_w^2 + h^2) / (2 * half_w)
    R = (half_w * half_w + h * h) / (2.0 * half_w)
    offset = R - half_w
    right_center_x = cx - offset
    left_center_x = cx + offset
    apex_angle_right = math.atan2(spring_y - apex_y, cx - right_center_x)

    pts = [(cx + half_w, bottom_y), (cx + half_w, spring_y)]
    steps = 48
    for i in range(1, steps + 1):
        a = apex_angle_right * (i / float(steps))
        x = right_center_x + R * math.cos(a)
        y = spring_y - R * math.sin(a)
        pts.append((x, y))
    for i in range(steps - 1, -1, -1):
        a = apex_angle_right * (i / float(steps))
        x = left_center_x - R * math.cos(a)
        y = spring_y - R * math.sin(a)
        pts.append((x, y))
    pts.append((cx - half_w, bottom_y))
    return pts


def draw_emblem_hi_res(size: int, mono: bool = False) -> Image.Image:
    """Renders emblem at high resolution (call at 2048px and downsample LANCZOS for silky AA)."""
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img, "RGBA")
    cx = size / 2.0
    s = size / 512.0

    gold_hi = (255, 255, 255, 255) if mono else (244, 211, 138, 255)
    gold_mid = (255, 255, 255, 200) if mono else (205, 152, 74, 255)
    ivory = (255, 255, 255, 255) if mono else (252, 249, 242, 255)

    # 1. True pointed Andalusian ogive Mihrab arch (outer + inner hairline)
    outer_pts = build_ogive_arch_points(cx, apex_y=64 * s, spring_y=236 * s, bottom_y=438 * s, half_w=150 * s)
    inner_pts = build_ogive_arch_points(cx, apex_y=84 * s, spring_y=238 * s, bottom_y=424 * s, half_w=134 * s)
    draw.polygon(outer_pts, outline=gold_hi, width=max(4, int(7 * s)))
    draw.polygon(inner_pts, outline=gold_mid, width=max(2, int(2.6 * s)))

    # 2. 8-point Rub el Hizb star medallion cleanly centered in upper arch (zero collision with book)
    star_cy = 212 * s
    star_r = 74 * s
    draw_star_rosette(
        draw, cx, star_cy, star_r,
        outline=gold_hi,
        width=max(4, int(5.5 * s)),
        fill=None if mono else (18, 66, 68, 170),
    )
    draw.ellipse(
        (cx - 46 * s, star_cy - 46 * s, cx + 46 * s, star_cy + 46 * s),
        fill=None,
        outline=gold_hi,
        width=max(3, int(3.5 * s)),
    )

    # 3. Seamless alpha-masked crescent + guiding star optically centered inside inner medallion
    cres_mask = Image.new("L", (size, size), 0)
    cm_draw = ImageDraw.Draw(cres_mask)
    ccx = cx - 4 * s
    ccy = star_cy + 1 * s
    cm_draw.ellipse((ccx - 24 * s, ccy - 24 * s, ccx + 24 * s, ccy + 24 * s), fill=255)
    cm_draw.ellipse((ccx - 10 * s, ccy - 28 * s, ccx + 32 * s, ccy + 14 * s), fill=0)
    # 4-point sparkle star nestled inside crescent curve
    sx, sy = cx + 13 * s, star_cy - 6 * s
    sr = 9 * s
    cm_draw.polygon(
        [
            (sx, sy - sr),
            (sx + sr * 0.34, sy - sr * 0.34),
            (sx + sr, sy),
            (sx + sr * 0.34, sy + sr * 0.34),
            (sx, sy + sr),
            (sx - sr * 0.34, sy + sr * 0.34),
            (sx - sr, sy),
            (sx - sr * 0.34, sy - sr * 0.34),
        ],
        fill=255,
    )
    gold_fill_layer = Image.new("RGBA", (size, size), gold_hi)
    img.paste(gold_fill_layer, (0, 0), cres_mask)
    draw = ImageDraw.Draw(img, "RGBA")

    # 4. Unified Illuminated Open Mushaf Book cleanly separated below the star (y ~ 318..396)
    by = 362 * s
    # Golden book cover / spine cradle beneath pages
    cover_pts = [
        (cx - 98 * s, by + 16 * s),
        (cx - 8 * s, by + 30 * s),
        (cx, by + 34 * s),
        (cx + 8 * s, by + 30 * s),
        (cx + 98 * s, by + 16 * s),
        (cx + 94 * s, by + 25 * s),
        (cx, by + 42 * s),
        (cx - 94 * s, by + 25 * s),
    ]
    draw.polygon(cover_pts, fill=gold_mid)

    left_page = [
        (cx - 3 * s, by + 24 * s),
        (cx - 88 * s, by + 12 * s),
        (cx - 96 * s, by - 36 * s),
        (cx - 8 * s, by - 20 * s),
    ]
    right_page = [
        (cx + 3 * s, by + 24 * s),
        (cx + 88 * s, by + 12 * s),
        (cx + 96 * s, by - 36 * s),
        (cx + 8 * s, by - 20 * s),
    ]
    draw.polygon(left_page, fill=ivory, outline=gold_mid, width=max(2, int(2.5 * s)))
    draw.polygon(right_page, fill=ivory, outline=gold_mid, width=max(2, int(2.5 * s)))

    # Crisp spine divider + delicate manuscript text lines on pages
    draw.line((cx, by - 20 * s, cx, by + 28 * s), fill=gold_mid, width=max(3, int(3.5 * s)))
    if not mono:
        line_col = (182, 160, 124, 150)
        for row in range(3):
            dy = (-12 + row * 12) * s
            draw.line((cx - 76 * s, by + dy - 6 * s, cx - 22 * s, by + dy + 4 * s), fill=line_col, width=max(2, int(2.2 * s)))
            draw.line((cx + 22 * s, by + dy + 4 * s, cx + 76 * s, by + dy - 6 * s), fill=line_col, width=max(2, int(2.2 * s)))

    return img


def make_jewel_background(size: int) -> Image.Image:
    bg = Image.new("RGBA", (size, size), (11, 30, 34, 255))
    px = bg.load()
    for y in range(size):
        ty = y / float(size)
        for x in range(size):
            tx = x / float(size)
            dist = math.hypot(tx - 0.5, ty - 0.42)
            glow = max(0.0, 1.0 - dist * 1.42)
            r = int(10 + 20 * glow)
            g = int(40 + 54 * glow)
            b = int(44 + 52 * glow)
            px[x, y] = (min(r, 255), min(g, 255), min(b, 255), 255)
    return bg


def generate_icons() -> Image.Image:
    hi = 2048
    out = 512

    # Background at 512px (smooth gradient)
    bg_out = make_jewel_background(out)
    bg_out.convert("RGB").save(IC_BG, "PNG", optimize=True)

    # Adaptive foreground at 4x -> LANCZOS downsample
    fg_hi = Image.new("RGBA", (hi, hi), (0, 0, 0, 0))
    emblem_fg = draw_emblem_hi_res(int(hi * 0.72), mono=False)
    off = (hi - emblem_fg.width) // 2
    fg_hi.paste(emblem_fg, (off, off), emblem_fg)
    fg_hi.resize((out, out), Image.Resampling.LANCZOS).save(IC_FG, "PNG", optimize=True)

    # Monochrome foreground at 4x -> LANCZOS downsample
    mono_hi = Image.new("RGBA", (hi, hi), (0, 0, 0, 0))
    emblem_mono = draw_emblem_hi_res(int(hi * 0.68), mono=True)
    moff = (hi - emblem_mono.width) // 2
    mono_hi.paste(emblem_mono, (moff, moff), emblem_mono)
    mono_hi.resize((out, out), Image.Resampling.LANCZOS).save(IC_MONO, "PNG", optimize=True)

    # Full Brand Icon (4x supersampled borderless version for banner + framed version for app/web)
    bg_hi = bg_out.resize((hi, hi), Image.Resampling.BILINEAR)
    emblem_full = draw_emblem_hi_res(int(hi * 0.90), mono=False)
    foff = (hi - emblem_full.width) // 2
    borderless_hi = bg_hi.copy()
    borderless_hi.paste(emblem_full, (foff, foff), emblem_full)
    borderless_512 = borderless_hi.resize((out, out), Image.Resampling.LANCZOS)

    framed_hi = borderless_hi.copy()
    fdraw = ImageDraw.Draw(framed_hi, "RGBA")
    fdraw.rounded_rectangle((48, 48, hi - 48, hi - 48), radius=340, outline=(231, 189, 114, 135), width=14)
    framed_512 = framed_hi.resize((out, out), Image.Resampling.LANCZOS)

    framed_512.convert("RGB").save(BRAND_ICON, "PNG", optimize=True)
    framed_512.convert("RGB").save(WEB_ICON, "PNG", optimize=True)
    print("Generated 4x-supersampled Sakinah v2.2 brand & adaptive icons.")
    return borderless_512


def draw_fitted_pill(draw, x, y, text, font, fill, text_fill, outline=None, pad_x=18, pad_y=8):
    bbox = draw.textbbox((0, 0), text, font=font)
    tw, th = bbox[2] - bbox[0], bbox[3] - bbox[1]
    w, h = tw + pad_x * 2, th + pad_y * 2
    draw.rounded_rectangle((x, y, x + w, y + h), radius=h // 2, fill=fill, outline=outline, width=1 if outline else 0)
    draw.text((x + pad_x - bbox[0], y + pad_y - bbox[1]), text, font=font, fill=text_fill)
    return w, h


def generate_banner(borderless_icon: Image.Image):
    W, H = 1600, 640
    canvas = Image.new("RGBA", (W, H), (11, 17, 20, 255))

    grad = Image.new("RGBA", (W, H))
    px = grad.load()
    for y in range(H):
        ty = y / float(H)
        for x in range(W):
            tx = x / float(W)
            r = int(10 + 14 * (1 - abs(tx - 0.3)) * (1 - ty * 0.4))
            g = int(26 + 48 * (1 - abs(tx - 0.3)) * (1 - ty * 0.35))
            b = int(31 + 48 * (1 - abs(tx - 0.3)) * (1 - ty * 0.35))
            px[x, y] = (min(r, 255), min(g, 255), min(b, 255), 255)
    canvas = Image.alpha_composite(canvas, grad)

    glow = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    gdraw = ImageDraw.Draw(glow, "RGBA")
    gdraw.ellipse((-100, -120, 640, 520), fill=(23, 78, 79, 95))
    gdraw.ellipse((980, -100, 1660, 540), fill=(166, 110, 39, 64))
    glow = glow.filter(ImageFilter.GaussianBlur(90))
    canvas = Image.alpha_composite(canvas, glow)

    lattice = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    ldraw = ImageDraw.Draw(lattice, "RGBA")
    for gx in range(96, W - 40, 160):
        for gy in range(96, H - 40, 160):
            draw_star_rosette(ldraw, gx, gy, 50, (231, 189, 114, 12), width=1)
    clip_mask = Image.new("L", (W, H), 0)
    ImageDraw.Draw(clip_mask).rounded_rectangle((40, 40, W - 40, H - 40), radius=18, fill=255)
    clipped = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    clipped.paste(lattice, (0, 0), clip_mask)
    canvas = Image.alpha_composite(canvas, clipped)

    scrim = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    ImageDraw.Draw(scrim, "RGBA").ellipse((-60, 110, 990, 620), fill=(8, 16, 19, 130))
    scrim = scrim.filter(ImageFilter.GaussianBlur(65))
    canvas = Image.alpha_composite(canvas, scrim)

    draw = ImageDraw.Draw(canvas, "RGBA")
    draw.rounded_rectangle((22, 22, W - 22, H - 22), radius=28, outline=(231, 189, 114, 92), width=2)
    draw.rounded_rectangle((32, 32, W - 32, H - 32), radius=22, outline=(111, 224, 200, 36), width=1)

    f_display = load_font("readex_pro_bold.ttf", 72)
    f_sub = load_font("ibm_plex_sans_arabic_semibold.ttf", 27)
    f_tag = load_font("ibm_plex_sans_arabic_bold.ttf", 18)
    f_chip = load_font("ibm_plex_sans_arabic_semibold.ttf", 17)
    f_small = load_font("ibm_plex_sans_arabic_medium.ttf", 15)
    f_row = load_font("ibm_plex_sans_arabic_medium.ttf", 14)
    f_card_title = load_font("readex_pro_bold.ttf", 21)

    left_x = 84
    # Single clean gold frame around borderless 4x-supersampled icon (no double border!)
    icon_resized = borderless_icon.convert("RGBA").resize((112, 112), Image.Resampling.LANCZOS)
    mask = Image.new("L", (112, 112), 0)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, 111, 111), radius=24, fill=255)
    draw.rounded_rectangle((left_x - 4, 78 - 4, left_x + 116, 78 + 116), radius=28, fill=(231, 189, 114, 44), outline=(231, 189, 114, 170), width=2)
    canvas.paste(icon_resized, (left_x, 78), mask)
    draw = ImageDraw.Draw(canvas, "RGBA")

    pill_x = left_x + 136
    draw_fitted_pill(
        draw, pill_x, 90, "v2.2.0  •  ANDALUSIAN SANCTUARY EDITION", f_tag,
        fill=(124, 86, 32, 180), text_fill=(255, 245, 218, 255), outline=(231, 189, 114, 180), pad_x=20, pad_y=9,
    )
    draw.text((pill_x, 144), "NO SOURCE, NO TEXT  •  ZERO ADS  •  OFFLINE-FIRST", font=f_chip, fill=(111, 224, 200, 250))

    draw.text((left_x, 220), "SAKINAH", font=f_display, fill=(252, 249, 242, 255))
    draw.text((left_x, 308), "Illuminated Islamic Library, In-App Shamela & Qibla", font=f_sub, fill=(228, 242, 238, 255))
    draw.text(
        (left_x, 356),
        "Kotlin 2.1  •  Compose M3  •  Media3 Background Audio  •  49 Classical Fiqh Books",
        font=f_chip,
        fill=(196, 224, 218, 245),
    )

    chips = [
        ("114 Surahs", "Mushaf + Audio"),
        ("49 Books", "4 Madhabs + Salaf"),
        ("In-App", "Shamela Reader"),
        ("Offline", "Prayer & Qibla"),
    ]
    cx, cy = left_x, 430
    for big, small in chips:
        cw, ch = 204, 88
        draw.rounded_rectangle((cx, cy, cx + cw, cy + ch), radius=18, fill=(19, 34, 40, 236), outline=(111, 224, 200, 112), width=1)
        draw.text((cx + 18, cy + 16), big, font=f_card_title, fill=(231, 189, 114, 255))
        draw.text((cx + 18, cy + 50), small, font=f_small, fill=(222, 238, 234, 245))
        cx += cw + 16

    draw.text((left_x, 552), "MIT Open Source  •  Room + DataStore  •  WCAG AA Parchment / Midnight / Obsidian", font=f_small, fill=(204, 228, 222, 245))

    px1, py1, px2, py2 = 1034, 64, 1524, 576
    draw.rounded_rectangle((px1, py1, px2, py2), radius=34, fill=(13, 24, 28, 245), outline=(231, 189, 114, 155), width=2)
    draw.rounded_rectangle((px1 + 14, py1 + 14, px2 - 14, py2 - 14), radius=24, fill=(245, 239, 228, 255))

    sx1, sy1, sx2 = px1 + 30, py1 + 30, px2 - 30
    draw.rounded_rectangle((sx1, sy1, sx2, sy1 + 96), radius=18, fill=(23, 78, 79, 255))
    draw.text((sx1 + 20, sy1 + 17), "SAKINAH v2.2", font=f_card_title, fill=(252, 249, 242, 255))
    draw.text((sx1 + 20, sy1 + 51), "Andalusian Parchment & Midnight UI", font=f_small, fill=(210, 240, 234, 245))

    py_card = sy1 + 114
    card_h = 166
    draw.rounded_rectangle((sx1, py_card, sx2, py_card + card_h), radius=16, fill=(252, 249, 242, 255), outline=(205, 178, 134, 180), width=1)
    draw_fitted_pill(draw, sx1 + 16, py_card + 16, "SHAMELA READER", f_row, fill=(23, 78, 79, 255), text_fill=(252, 249, 242, 255), pad_x=14, pad_y=6)
    draw.text((sx1 + 16, py_card + 54), "Four Madhabs + Ahl al-Sunnah", font=f_chip, fill=(23, 31, 30, 255))
    draw.text((sx1 + 16, py_card + 82), "Read Hanafi, Maliki, Shafi'i, Hanbali", font=f_row, fill=(83, 94, 91, 255))
    draw.text((sx1 + 16, py_card + 105), "& Salaf classics inside the app with", font=f_row, fill=(83, 94, 91, 255))
    draw.text((sx1 + 16, py_card + 128), "TOC, footnotes & HTTPS proof.", font=f_row, fill=(23, 78, 79, 255))

    b_y = py_card + card_h + 16
    badges = [
        ("MEDIA3 AUDIO", "Lock-Screen & Sleep Timer"),
        ("PRAYER & QIBLA", "27 Cities + Live Compass"),
        ("ZERO ADS", "Verified Open Source MIT"),
    ]
    for idx, (bt, bd) in enumerate(badges):
        by = b_y + idx * 52
        draw.rounded_rectangle((sx1, by, sx2, by + 43), radius=12, fill=(252, 249, 242, 255), outline=(221, 210, 190, 255), width=1)
        draw.ellipse((sx1 + 14, by + 16, sx1 + 26, by + 28), fill=(166, 110, 39, 255))
        draw.text((sx1 + 36, by + 12), f"{bt}  —  {bd}", font=f_row, fill=(23, 31, 30, 255))

    canvas.convert("RGB").save(OUT_BANNER, "PNG", optimize=True)
    canvas.convert("RGB").save(WEB_BANNER, "PNG", optimize=True)
    print(f"Saved banner: {OUT_BANNER} ({OUT_BANNER.stat().st_size} bytes)")


if __name__ == "__main__":
    borderless = generate_icons()
    generate_banner(borderless)
