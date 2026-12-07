from pathlib import Path
import math
from PIL import Image, ImageDraw, ImageFilter, ImageFont

ROOT = Path(__file__).resolve().parent.parent
DOCS_IMG = ROOT / "docs" / "images"
WEB_IMG = ROOT / "website" / "assets"
FONT_DIR = ROOT / "core" / "ui" / "src" / "main" / "res" / "font"
BRAND_ICON = ROOT / "core" / "ui" / "src" / "main" / "res" / "drawable" / "sakinah_brand_icon.png"


def load_font(name: str, size: int) -> ImageFont.FreeTypeFont:
    for p in [FONT_DIR / name, Path("C:/Windows/Fonts/segoeuib.ttf"), Path("C:/Windows/Fonts/segoeui.ttf")]:
        if p.exists():
            return ImageFont.truetype(str(p), size)
    return ImageFont.load_default()


def draw_star(draw, cx, cy, r, outline, width=1):
    p1, p2 = [], []
    for i in range(4):
        a1 = math.radians(i * 90)
        a2 = math.radians(i * 90 + 45)
        p1.append((cx + r * math.cos(a1), cy + r * math.sin(a1)))
        p2.append((cx + r * math.cos(a2), cy + r * math.sin(a2)))
    draw.polygon(p1, outline=outline, width=width)
    draw.polygon(p2, outline=outline, width=width)


def draw_pill(draw, x, y, text, font, fill, text_fill, outline=None, pad_x=14, pad_y=6):
    bb = draw.textbbox((0, 0), text, font=font)
    tw, th = bb[2] - bb[0], bb[3] - bb[1]
    w, h = tw + pad_x * 2, th + pad_y * 2
    draw.rounded_rectangle((x, y, x + w, y + h), radius=h // 2, fill=fill, outline=outline, width=1 if outline else 0)
    draw.text((x + pad_x - bb[0], y + pad_y - bb[1]), text, font=font, fill=text_fill)
    return w, h


def draw_centered_text(draw, cx, y, text, font, fill):
    bb = draw.textbbox((0, 0), text, font=font)
    tw = bb[2] - bb[0]
    draw.text((cx - tw / 2 - bb[0], y - bb[1]), text, font=font, fill=fill)


def make_backdrop(w: int, h: int) -> Image.Image:
    canvas = Image.new("RGBA", (w, h), (11, 17, 20, 255))
    px = canvas.load()
    for y in range(h):
        ty = y / float(h)
        for x in range(w):
            tx = x / float(w)
            r = int(10 + 11 * (1 - abs(tx - 0.5)) * (1 - ty * 0.35))
            g = int(22 + 38 * (1 - abs(tx - 0.5)) * (1 - ty * 0.35))
            b = int(26 + 38 * (1 - abs(tx - 0.5)) * (1 - ty * 0.35))
            px[x, y] = (r, g, b, 255)

    glow = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    gd = ImageDraw.Draw(glow, "RGBA")
    gd.ellipse((-80, -80, w * 0.45, h * 0.85), fill=(23, 78, 79, 85))
    gd.ellipse((w * 0.55, -60, w + 100, h * 0.9), fill=(166, 110, 39, 52))
    glow = glow.filter(ImageFilter.GaussianBlur(85))
    canvas = Image.alpha_composite(canvas, glow)

    lattice = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    ld = ImageDraw.Draw(lattice, "RGBA")
    for gx in range(88, w - 36, 148):
        for gy in range(88, h - 36, 148):
            draw_star(ld, gx, gy, 44, (231, 189, 114, 11), width=1)
    mask = Image.new("L", (w, h), 0)
    ImageDraw.Draw(mask).rounded_rectangle((30, 30, w - 30, h - 30), radius=18, fill=255)
    clipped = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    clipped.paste(lattice, (0, 0), mask)
    canvas = Image.alpha_composite(canvas, clipped)

    d = ImageDraw.Draw(canvas, "RGBA")
    d.rounded_rectangle((18, 18, w - 18, h - 18), radius=24, outline=(231, 189, 114, 82), width=2)
    return canvas


def draw_phone_shell(draw, x, y, w, h, screen_bg, border_col):
    draw.rounded_rectangle((x, y, x + w, y + h), radius=34, fill=(14, 22, 26, 250), outline=border_col, width=2)
    ix, iy, iw, ih = x + 11, y + 11, w - 22, h - 22
    draw.rounded_rectangle((ix, iy, ix + iw, iy + ih), radius=24, fill=screen_bg)
    # Camera pill notch
    draw.rounded_rectangle((x + w // 2 - 34, iy + 8, x + w // 2 + 34, iy + 18), radius=5, fill=(14, 22, 26, 195))
    return ix, iy, iw, ih


def generate_four_screens_showcase():
    W, H = 1600, 760
    canvas = make_backdrop(W, H)
    draw = ImageDraw.Draw(canvas, "RGBA")

    f_title = load_font("readex_pro_bold.ttf", 34)
    f_sub = load_font("ibm_plex_sans_arabic_medium.ttf", 18)
    f_cap = load_font("readex_pro_bold.ttf", 17)
    f_cap_sub = load_font("ibm_plex_sans_arabic_medium.ttf", 13)
    f_h = load_font("readex_pro_bold.ttf", 16)
    f_b = load_font("ibm_plex_sans_arabic_semibold.ttf", 13)
    f_s = load_font("ibm_plex_sans_arabic_medium.ttf", 12)
    f_xs = load_font("ibm_plex_sans_arabic_medium.ttf", 11)

    draw_centered_text(draw, W / 2, 44, "SAKINAH v2.2 — FOUR CORE EXPERIENCES", f_title, (252, 249, 242, 255))
    draw_centered_text(
        draw, W / 2, 88,
        "Andalusian Parchment  •  In-App Shamela Reader  •  Offline Qibla & Prayer  •  Media3 Background Audio",
        f_sub, (186, 224, 216, 240),
    )

    pw, ph = 332, 548
    gap = 38
    total_w = pw * 4 + gap * 3
    start_x = (W - total_w) // 2
    py = 132

    # ---- Phone 1: Bento Home (Andalusian Parchment Light) ----
    x1 = start_x
    ix, iy, iw, ih = draw_phone_shell(draw, x1, py, pw, ph, (245, 239, 228, 255), (231, 189, 114, 150))
    px = ix + 14
    bw = iw - 28
    # Hero Card
    draw.rounded_rectangle((px, iy + 28, px + bw, iy + 132), radius=18, fill=(23, 78, 79, 255))
    draw.text((px + 14, iy + 40), "Andalusian Sanctuary", font=f_h, fill=(252, 249, 242, 255))
    draw.text((px + 14, iy + 64), "Source-First Islamic Library", font=f_xs, fill=(208, 238, 232, 240))
    draw_pill(draw, px + 14, iy + 90, "v2.2  •  NO ADS", f_xs, (166, 110, 39, 235), (255, 245, 218, 255), pad_x=10, pad_y=4)
    draw_pill(draw, px + 134, iy + 90, "Asr 3:42 PM", f_xs, (13, 52, 54, 255), (230, 248, 242, 255), outline=(111, 224, 200, 165), pad_x=10, pad_y=4)

    # Asymmetric Bento Row 1
    b1y = iy + 144
    w_left = int(bw * 0.57)
    w_right = bw - w_left - 8
    draw.rounded_rectangle((px, b1y, px + w_left, b1y + 124), radius=16, fill=(252, 249, 242, 255), outline=(221, 210, 190, 255), width=1)
    draw.text((px + 12, b1y + 12), "Mushaf & Wird", font=f_b, fill=(23, 31, 30, 255))
    draw.text((px + 12, b1y + 32), "Surah Al-Kahf  •  14d", font=f_xs, fill=(81, 94, 91, 255))
    draw.rounded_rectangle((px + 12, b1y + 56, px + w_left - 12, b1y + 62), radius=3, fill=(227, 240, 238, 255))
    draw.rounded_rectangle((px + 12, b1y + 56, px + int((w_left - 24) * 0.65), b1y + 62), radius=3, fill=(23, 78, 79, 255))
    draw.rounded_rectangle((px + 12, b1y + 78, px + w_left - 12, b1y + 108), radius=10, fill=(23, 78, 79, 255))
    draw_centered_text(draw, px + w_left / 2, b1y + 86, "Resume Reading", f_xs, (252, 249, 242, 255))

    rx = px + w_left + 8
    draw.rounded_rectangle((rx, b1y, rx + w_right, b1y + 124), radius=16, fill=(244, 232, 209, 255), outline=(186, 146, 86, 170), width=1)
    draw.text((rx + 10, b1y + 12), "Qibla", font=f_b, fill=(156, 102, 31, 255))
    draw.text((rx + 10, b1y + 38), "113.2°", font=f_h, fill=(23, 31, 30, 255))
    draw.text((rx + 10, b1y + 64), "Asr Next", font=f_xs, fill=(23, 78, 79, 255))
    draw.text((rx + 10, b1y + 86), "in 1h 18m", font=f_xs, fill=(81, 94, 91, 255))

    # Asymmetric Bento Row 2
    b2y = b1y + 136
    draw.rounded_rectangle((px, b2y, px + bw, b2y + 92), radius=16, fill=(227, 240, 238, 255), outline=(23, 78, 79, 95), width=1)
    draw_pill(draw, px + 12, b2y + 12, "49 VERIFIED BOOKS", f_xs, (23, 78, 79, 255), (252, 249, 242, 255), pad_x=10, pad_y=4)
    draw.text((px + 12, b2y + 42), "Four Madhabs & Ahl al-Sunnah", font=f_b, fill=(23, 31, 30, 255))
    draw.text((px + 12, b2y + 64), "Hanafi • Maliki • Shafi'i • Hanbali • Salaf", font=f_xs, fill=(81, 94, 91, 255))

    # Core Pillars Triptych
    b3y = b2y + 104
    tw3 = (bw - 12) // 3
    for i, (pt, ps) in enumerate([("Bukhari", "97 Books"), ("Muslim", "57 Books"), ("Tasbih", "7 Sunnah")]):
        tx = px + i * (tw3 + 6)
        draw.rounded_rectangle((tx, b3y, tx + tw3, b3y + 68), radius=13, fill=(252, 249, 242, 255), outline=(221, 210, 190, 255), width=1)
        draw.text((tx + 10, b3y + 14), pt, font=f_b, fill=(23, 78, 79, 255))
        draw.text((tx + 10, b3y + 38), ps, font=f_xs, fill=(81, 94, 91, 255))

    # Floating Glass Dock
    draw.rounded_rectangle((px, iy + ih - 50, px + bw, iy + ih - 10), radius=20, fill=(252, 249, 242, 245), outline=(23, 78, 79, 75), width=1)
    draw.rounded_rectangle((px + 10, iy + ih - 43, px + 68, iy + ih - 17), radius=13, fill=(227, 240, 238, 255))
    draw_centered_text(draw, px + 39, iy + ih - 37, "Home", f_xs, (23, 78, 79, 255))
    for i, lbl in enumerate(["Books", "Quran", "Dhikr", "More"]):
        draw_centered_text(draw, px + 96 + i * 50, iy + ih - 37, lbl, f_xs, (105, 118, 114, 255))

    # ---- Phone 2: In-App Shamela Book Reader (Parchment Mode) ----
    x2 = start_x + pw + gap
    ix, iy, iw, ih = draw_phone_shell(draw, x2, py, pw, ph, (245, 239, 228, 255), (231, 189, 114, 150))
    px = ix + 14
    draw.text((px, iy + 30), "Al-Mughni — Ibn Qudamah", font=f_h, fill=(23, 31, 30, 255))
    draw.text((px, iy + 52), "Page 68 of 7955  •  In-App Shamela", font=f_xs, fill=(23, 78, 79, 255))

    # Parchment Reading Card
    ry = iy + 78
    draw.rounded_rectangle((px, ry, px + bw, ry + 242), radius=18, fill=(255, 251, 242, 255), outline=(205, 178, 134, 190), width=1)
    draw_pill(draw, px + 14, ry + 14, "BOOK OF PURITY", f_xs, (227, 240, 238, 255), (23, 78, 79, 255), pad_x=10, pad_y=4)
    draw_pill(draw, px + 148, ry + 14, "TOC READY", f_xs, (244, 232, 209, 255), (156, 102, 31, 255), pad_x=10, pad_y=4)
    lines = [
        "Chapter on Water & Purification:",
        "Rendered directly from shamela.ws",
        "with clean book paragraphs, live",
        "font controls, and chapter index.",
        "",
        "Every book across Hanafi, Maliki,",
        "Shafi'i, Hanbali & Salaf sources",
        "opens inside Sakinah natively.",
    ]
    ly = ry + 48
    for ln in lines:
        draw.text((px + 14, ly), ln, font=f_s, fill=(23, 31, 30, 240))
        ly += 22

    # Footnotes Card
    fy = ry + 254
    draw.rounded_rectangle((px, fy, px + bw, fy + 86), radius=14, fill=(237, 228, 211, 255), outline=(205, 188, 160, 255), width=1)
    draw.text((px + 12, fy + 10), "FOOTNOTES (AL-HAMISH)", font=f_xs, fill=(156, 102, 31, 255))
    draw.text((px + 12, fy + 32), "(1) Narrated by Al-Bukhari & Muslim.", font=f_xs, fill=(81, 94, 91, 255))
    draw.text((px + 12, fy + 52), "Source: shamela.ws/book/6910/68", font=f_xs, fill=(23, 78, 79, 255))

    # Source Proof Strip
    sy = fy + 96
    draw.rounded_rectangle((px, sy, px + bw, sy + 36), radius=12, fill=(227, 240, 238, 255), outline=(23, 78, 79, 95), width=1)
    draw_centered_text(draw, px + bw / 2, sy + 11, "Verified HTTPS  •  Room Page Bookmark", f_xs, (23, 78, 79, 255))

    # Pagination Footer
    pby = iy + ih - 46
    draw.rounded_rectangle((px, pby, px + 84, pby + 34), radius=12, fill=(252, 249, 242, 255), outline=(205, 190, 168, 255), width=1)
    draw_centered_text(draw, px + 42, pby + 10, "Prev", f_xs, (23, 31, 30, 255))
    draw.rounded_rectangle((px + 94, pby, px + bw - 94, pby + 34), radius=12, fill=(252, 249, 242, 255), outline=(23, 78, 79, 255), width=1)
    draw_centered_text(draw, px + bw / 2, pby + 10, "p. 68", f_xs, (23, 78, 79, 255))
    draw.rounded_rectangle((px + bw - 84, pby, px + bw, pby + 34), radius=12, fill=(23, 78, 79, 255))
    draw_centered_text(draw, px + bw - 42, pby + 10, "Next", f_xs, (252, 249, 242, 255))

    # ---- Phone 3: Prayer Times & Live Qibla Compass (Midnight Sanctuary Dark) ----
    x3 = start_x + (pw + gap) * 2
    ix, iy, iw, ih = draw_phone_shell(draw, x3, py, pw, ph, (11, 17, 20, 255), (111, 224, 200, 140))
    px = ix + 14
    draw.text((px, iy + 30), "Prayer & Live Qibla", font=f_h, fill=(245, 242, 234, 255))
    draw.text((px, iy + 52), "Offline Astronomy  •  27 Cities + GPS", font=f_xs, fill=(111, 224, 200, 240))

    # Compass Dial in center-top
    ccx = ix + iw / 2
    ccy = iy + 190
    cr = 92
    draw.ellipse((ccx - cr, ccy - cr, ccx + cr, ccy + cr), fill=(19, 29, 34, 255), outline=(111, 224, 200, 170), width=3)
    draw.ellipse((ccx - cr + 14, ccy - cr + 14, ccx + cr - 14, ccy + cr - 14), outline=(231, 189, 114, 75), width=1)
    for deg in range(0, 360, 15):
        rad = math.radians(deg)
        r0 = cr - (14 if deg % 90 == 0 else 8)
        col = (255, 130, 130, 255) if deg == 0 else (184, 197, 194, 140)
        draw.line((ccx + r0 * math.sin(rad), ccy - r0 * math.cos(rad), ccx + (cr - 2) * math.sin(rad), ccy - (cr - 2) * math.cos(rad)), fill=col, width=2 if deg % 90 == 0 else 1)
    # Golden Qibla Pointer accurately oriented at 113.2° SE (clockwise from North)
    qrad = math.radians(113.2)
    qx, qy = ccx + (cr - 24) * math.sin(qrad), ccy - (cr - 24) * math.cos(qrad)
    draw.line((ccx, ccy, qx, qy), fill=(231, 189, 114, 255), width=5)
    draw.ellipse((qx - 10, qy - 10, qx + 10, qy + 10), fill=(11, 17, 20, 255), outline=(231, 189, 114, 255), width=3)
    draw.ellipse((ccx - 7, ccy - 7, ccx + 7, ccy + 7), fill=(111, 224, 200, 255))

    q_label = "QIBLA  •  113.2° SE"
    qbb = draw.textbbox((0, 0), q_label, font=f_xs)
    q_pill_w = (qbb[2] - qbb[0]) + 28
    draw_pill(draw, int(ccx - q_pill_w / 2), iy + 296, q_label, f_xs, (22, 50, 53, 255), (111, 224, 200, 255), outline=(111, 224, 200, 150), pad_x=14, pad_y=5)

    # Compact Prayer Times List
    pty = iy + 334
    for idx, (pn, pt, active) in enumerate([("Fajr", "05:18 AM", False), ("Dhuhr", "12:14 PM", False), ("Asr  •  Next", "03:42 PM", True), ("Maghrib", "05:56 PM", False), ("Isha", "07:26 PM", False)]):
        ry = pty + idx * 36
        fill = (22, 50, 53, 255) if active else (19, 29, 34, 255)
        out = (111, 224, 200, 190) if active else (38, 59, 66, 255)
        draw.rounded_rectangle((px, ry, px + bw, ry + 30), radius=10, fill=fill, outline=out, width=1)
        draw.text((px + 12, ry + 7), pn, font=f_xs, fill=(111, 224, 200, 255) if active else (245, 242, 234, 235))
        bb = draw.textbbox((0, 0), pt, font=f_xs)
        draw.text((px + bw - 12 - (bb[2] - bb[0]), ry + 7), pt, font=f_xs, fill=(231, 189, 114, 255) if active else (184, 197, 194, 235))

    # ---- Phone 4: Media3 Background Audio Sheet (Obsidian Night AMOLED) ----
    x4 = start_x + (pw + gap) * 3
    ix, iy, iw, ih = draw_phone_shell(draw, x4, py, pw, ph, (5, 7, 8, 255), (231, 189, 114, 150))
    px = ix + 14
    draw.text((px, iy + 30), "Background Audio", font=f_h, fill=(245, 242, 234, 255))
    draw.text((px, iy + 52), "Media3 Session  •  Lock-Screen Ready", font=f_xs, fill=(231, 189, 114, 240))

    # Album / Surah Jewel Card
    ay = iy + 82
    draw.rounded_rectangle((px, ay, px + bw, ay + 150), radius=20, fill=(17, 36, 40, 255), outline=(231, 189, 114, 130), width=1)
    draw_centered_text(draw, ix + iw / 2, ay + 24, "SURAH AL-KAHF", f_h, (252, 249, 242, 255))
    draw_centered_text(draw, ix + iw / 2, ay + 52, "Mishary Alafasy  •  Hafs", f_s, (111, 224, 200, 240))
    # Stylized waveform bars
    wx = px + 34
    heights = [14, 28, 20, 42, 30, 50, 36, 46, 26, 38, 22, 44, 30, 24, 16]
    for i, bh in enumerate(heights):
        col = (231, 189, 114, 240) if i < 9 else (111, 224, 200, 95)
        draw.rounded_rectangle((wx + i * 15, ay + 116 - bh // 2, wx + i * 15 + 7, ay + 116 + bh // 2), radius=3, fill=col)

    # Scrubber + Time
    scy = ay + 168
    draw.rounded_rectangle((px, scy, px + bw, scy + 6), radius=3, fill=(34, 54, 60, 255))
    draw.rounded_rectangle((px, scy, px + int(bw * 0.62), scy + 6), radius=3, fill=(111, 224, 200, 255))
    draw.ellipse((px + int(bw * 0.62) - 7, scy - 4, px + int(bw * 0.62) + 7, scy + 10), fill=(231, 189, 114, 255))
    draw.text((px, scy + 14), "14:22", font=f_xs, fill=(184, 197, 194, 230))
    draw.text((px + bw - 36, scy + 14), "23:10", font=f_xs, fill=(184, 197, 194, 230))

    # Transport Controls
    tcy = scy + 62
    draw.ellipse((ix + iw / 2 - 28, tcy - 28, ix + iw / 2 + 28, tcy + 28), fill=(111, 224, 200, 255))
    draw.rectangle((ix + iw / 2 - 9, tcy - 11, ix + iw / 2 - 3, tcy + 11), fill=(10, 38, 39, 255))
    draw.rectangle((ix + iw / 2 + 3, tcy - 11, ix + iw / 2 + 9, tcy + 11), fill=(10, 38, 39, 255))
    draw_centered_text(draw, ix + iw / 2 - 72, tcy - 7, "-10s", f_b, (245, 242, 234, 240))
    draw_centered_text(draw, ix + iw / 2 + 72, tcy - 7, "+10s", f_b, (245, 242, 234, 240))

    # Speed & Sleep Timer Cards
    spy = tcy + 46
    draw.rounded_rectangle((px, spy, px + bw, spy + 48), radius=14, fill=(13, 20, 24, 255), outline=(34, 54, 60, 255), width=1)
    draw.text((px + 12, spy + 15), "SPEED  •  0.75x  1.0x  1.25x  1.5x", font=f_xs, fill=(111, 224, 200, 245))
    sly = spy + 58
    draw.rounded_rectangle((px, sly, px + bw, sly + 52), radius=14, fill=(40, 34, 23, 255), outline=(231, 189, 114, 145), width=1)
    draw.text((px + 12, sly + 10), "SLEEP TIMER ACTIVE  •  29:45", font=f_xs, fill=(231, 189, 114, 255))
    draw.text((px + 12, sly + 29), "Repeat One: ON (Memorization)", font=f_xs, fill=(204, 220, 215, 235))

    # Bottom Captions beneath each phone
    captions = [
        ("Andalusian Bento Home", "Parchment Light  •  WCAG AA"),
        ("In-App Shamela Reader", "48 Shamela  •  TOC & Footnotes"),
        ("Prayer & Qibla Compass", "Midnight Dark  •  60fps Sensor"),
        ("Media3 Background Audio", "Obsidian AMOLED  •  Sleep Timer"),
    ]
    for idx, (ct, cs) in enumerate(captions):
        cx = start_x + idx * (pw + gap) + pw / 2
        draw_centered_text(draw, cx, py + ph + 16, ct, f_cap, (252, 249, 242, 255))
        draw_centered_text(draw, cx, py + ph + 42, cs, f_cap_sub, (182, 214, 206, 235))

    DOCS_IMG.mkdir(parents=True, exist_ok=True)
    WEB_IMG.mkdir(parents=True, exist_ok=True)
    p1 = DOCS_IMG / "sakinah-v22-screens-showcase.png"
    p2 = WEB_IMG / "sakinah-v22-screens-showcase.png"
    canvas.convert("RGB").save(p1, "PNG", optimize=True)
    canvas.convert("RGB").save(p2, "PNG", optimize=True)
    print(f"Saved 4-screen showcase: {p1} ({p1.stat().st_size} bytes)")


def generate_madhabs_architecture_card():
    W, H = 1600, 440
    canvas = make_backdrop(W, H)
    draw = ImageDraw.Draw(canvas, "RGBA")

    f_title = load_font("readex_pro_bold.ttf", 32)
    f_sub = load_font("ibm_plex_sans_arabic_medium.ttf", 17)
    f_card_h = load_font("readex_pro_bold.ttf", 20)
    f_card_n = load_font("ibm_plex_sans_arabic_bold.ttf", 14)
    f_card_b = load_font("ibm_plex_sans_arabic_medium.ttf", 13)

    draw_centered_text(draw, W / 2, 42, "49 VERIFIED CLASSICS  •  FOUR FIQH MADHABS & AHL AL-SUNNAH", f_title, (252, 249, 242, 255))
    draw_centered_text(
        draw, W / 2, 84,
        "Every single reference verified live on shamela.ws & binbaz.org.sa — readable directly inside Sakinah",
        f_sub, (186, 224, 216, 240),
    )

    schools = [
        ("HANAFI FIQH", "9 Classics", (23, 78, 79, 235), ["Al-Asl (Al-Shaybani)", "Al-Mabsut (Al-Sarakhsi)", "Bada'i al-Sana'i", "Al-Hidayah & Radd al-Muhtar"]),
        ("MALIKI FIQH", "9 Classics", (156, 102, 31, 215), ["Al-Mudawwanah al-Kubra", "Al-Risalah (Qayrawani)", "Bidayat al-Mujtahid", "Mawahib al-Jalil & Al-Kafi"]),
        ("SHAFI'I FIQH", "10 Classics", (30, 90, 120, 225), ["Kitab al-Umm (Al-Shafi'i)", "Al-Majmu' (Al-Nawawi)", "Minhaj al-Talibin", "Mughni & Nihayat al-Muhtaj"]),
        ("HANBALI FIQH", "10 Classics", (91, 75, 58, 230), ["Al-Mughni (Ibn Qudamah)", "Al-Kafi & Al-Muqni'", "Zad al-Mustaqni' & Al-Rawd", "Al-Sharh al-Mumti'"]),
        ("SUNNI & SALAF", "11 Classics", (36, 98, 78, 230), ["Usul al-Sunnah (Ahmad)", "Al-Aqidah al-Wasitiyyah", "Al-Tahawiyyah & Al-Tawhid", "Imam Ibn Baz Fatawa"]),
    ]

    cw = 282
    ch = 248
    gap = 20
    sx = (W - (cw * 5 + gap * 4)) // 2
    cy = 136

    for i, (title, count, accent, books) in enumerate(schools):
        cx = sx + i * (cw + gap)
        draw.rounded_rectangle((cx, cy, cx + cw, cy + ch), radius=20, fill=(17, 29, 34, 242), outline=(231, 189, 114, 118), width=1)
        # Top colored accent bar
        draw.rounded_rectangle((cx + 14, cy + 14, cx + cw - 14, cy + 20), radius=3, fill=accent)
        draw.text((cx + 18, cy + 32), title, font=f_card_h, fill=(252, 249, 242, 255))
        draw_pill(draw, cx + 18, cy + 64, count, f_card_n, accent, (255, 247, 230, 255), pad_x=12, pad_y=4)
        ly = cy + 106
        for b in books:
            draw.ellipse((cx + 18, ly + 6, cx + 24, ly + 12), fill=(231, 189, 114, 235))
            draw.text((cx + 32, ly), b, font=f_card_b, fill=(214, 232, 227, 240))
            ly += 31

    p1 = DOCS_IMG / "sakinah-v22-madhabs-showcase.png"
    p2 = WEB_IMG / "sakinah-v22-madhabs-showcase.png"
    canvas.convert("RGB").save(p1, "PNG", optimize=True)
    canvas.convert("RGB").save(p2, "PNG", optimize=True)
    print(f"Saved Madhabs showcase: {p1} ({p1.stat().st_size} bytes)")


def generate_svg_divider():
    svg = """<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1200 36" fill="none">
  <defs>
    <linearGradient id="gLine" x1="0" y1="18" x2="1200" y2="18" gradientUnits="userSpaceOnUse">
      <stop offset="0%" stop-color="#C79A4B" stop-opacity="0"/>
      <stop offset="38%" stop-color="#C79A4B" stop-opacity="0.65"/>
      <stop offset="50%" stop-color="#174E4F" stop-opacity="0.9"/>
      <stop offset="62%" stop-color="#C79A4B" stop-opacity="0.65"/>
      <stop offset="100%" stop-color="#C79A4B" stop-opacity="0"/>
    </linearGradient>
  </defs>
  <line x1="40" y1="18" x2="555" y2="18" stroke="url(#gLine)" stroke-width="1.4"/>
  <line x1="645" y1="18" x2="1160" y2="18" stroke="url(#gLine)" stroke-width="1.4"/>
  <g transform="translate(600, 18)">
    <rect x="-9" y="-9" width="18" height="18" stroke="#C79A4B" stroke-width="1.5" fill="none"/>
    <rect x="-9" y="-9" width="18" height="18" transform="rotate(45)" stroke="#C79A4B" stroke-width="1.5" fill="none"/>
    <circle r="3.5" fill="#C79A4B"/>
  </g>
</svg>
"""
    (DOCS_IMG / "divider-andalusian.svg").write_text(svg, encoding="utf-8")
    print("Saved Andalusian SVG divider.")


if __name__ == "__main__":
    generate_four_screens_showcase()
    generate_madhabs_architecture_card()
    generate_svg_divider()
