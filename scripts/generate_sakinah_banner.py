from pathlib import Path
import math
from PIL import Image, ImageDraw, ImageFilter, ImageFont

ROOT = Path(__file__).resolve().parent.parent
OUT_PATH = ROOT / "docs" / "images" / "sakinah-v2-hero-banner.png"
WEBSITE_BANNER = ROOT / "website" / "assets" / "sakinah-v2-hero-banner.png"
ICON_PATH = ROOT / "core" / "ui" / "src" / "main" / "res" / "drawable" / "sakinah_brand_icon.png"
FONT_DIR = ROOT / "core" / "ui" / "src" / "main" / "res" / "font"

W, H = 1600, 640


def load_font(name: str, size: int) -> ImageFont.FreeTypeFont:
    candidates = [
        FONT_DIR / name,
        Path("C:/Windows/Fonts/segoeuib.ttf"),
        Path("C:/Windows/Fonts/segoeui.ttf"),
    ]
    for p in candidates:
        if p.exists():
            return ImageFont.truetype(str(p), size)
    return ImageFont.load_default()


def draw_star_rosette(draw: ImageDraw.ImageDraw, cx: int, cy: int, r: int, color: tuple):
    pts1 = []
    pts2 = []
    for i in range(4):
        a1 = math.radians(i * 90)
        a2 = math.radians(i * 90 + 45)
        pts1.append((cx + r * math.cos(a1), cy + r * math.sin(a1)))
        pts2.append((cx + r * math.cos(a2), cy + r * math.sin(a2)))
    draw.polygon(pts1, outline=color)
    draw.polygon(pts2, outline=color)
    draw.ellipse((cx - r * 0.42, cy - r * 0.42, cx + r * 0.42, cy + r * 0.42), outline=color)


def draw_fitted_pill(
    draw: ImageDraw.ImageDraw,
    x: int,
    y: int,
    text: str,
    font: ImageFont.FreeTypeFont,
    fill: tuple,
    text_fill: tuple,
    outline: tuple | None = None,
    pad_x: int = 18,
    pad_y: int = 8,
):
    bbox = draw.textbbox((0, 0), text, font=font)
    tw = bbox[2] - bbox[0]
    th = bbox[3] - bbox[1]
    w = tw + pad_x * 2
    h = th + pad_y * 2
    draw.rounded_rectangle((x, y, x + w, y + h), radius=h // 2, fill=fill, outline=outline, width=1 if outline else 0)
    draw.text((x + pad_x - bbox[0], y + pad_y - bbox[1]), text, font=font, fill=text_fill)
    return w, h


def main():
    canvas = Image.new("RGBA", (W, H), (7, 21, 17, 255))

    # Rich emerald velvet gradient
    grad = Image.new("RGBA", (W, H))
    px = grad.load()
    for y in range(H):
        ty = y / float(H)
        for x in range(W):
            tx = x / float(W)
            r = int(6 + 10 * tx * (1 - ty * 0.4) + 4 * (1 - ty))
            g = int(20 + 46 * (1 - abs(tx - 0.35)) * (1 - ty * 0.35))
            b = int(17 + 34 * (1 - abs(tx - 0.35)) * (1 - ty * 0.35))
            px[x, y] = (min(r, 255), min(g, 255), min(b, 255), 255)
    canvas = Image.alpha_composite(canvas, grad)

    # Soft luminous emerald & antique gold ambient glows
    glow = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    gdraw = ImageDraw.Draw(glow, "RGBA")
    gdraw.ellipse((-120, -140, 620, 560), fill=(26, 138, 112, 62))
    gdraw.ellipse((980, -120, 1680, 560), fill=(195, 148, 75, 52))
    gdraw.ellipse((320, 300, 1020, 780), fill=(15, 91, 76, 52))
    glow = glow.filter(ImageFilter.GaussianBlur(90))
    canvas = Image.alpha_composite(canvas, glow)

    # Subtle geometric star-rosette lattice clipped strictly inside inner frame
    lattice = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    ldraw = ImageDraw.Draw(lattice, "RGBA")
    for gx in range(96, W - 40, 160):
        for gy in range(96, H - 40, 160):
            draw_star_rosette(ldraw, gx, gy, 52, (224, 185, 115, 11))
    clip_mask = Image.new("L", (W, H), 0)
    ImageDraw.Draw(clip_mask).rounded_rectangle((40, 40, W - 40, H - 40), radius=18, fill=255)
    clipped_lattice = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    clipped_lattice.paste(lattice, (0, 0), clip_mask)
    canvas = Image.alpha_composite(canvas, clipped_lattice)

    # Soft dark emerald scrim behind left typography for effortless WCAG AA legibility
    scrim = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    sdraw = ImageDraw.Draw(scrim, "RGBA")
    sdraw.ellipse((-40, 130, 980, 620), fill=(5, 18, 14, 115))
    scrim = scrim.filter(ImageFilter.GaussianBlur(65))
    canvas = Image.alpha_composite(canvas, scrim)

    draw = ImageDraw.Draw(canvas, "RGBA")

    # Outer delicate double frame
    draw.rounded_rectangle((22, 22, W - 22, H - 22), radius=28, outline=(195, 148, 75, 86), width=2)
    draw.rounded_rectangle((32, 32, W - 32, H - 32), radius=22, outline=(167, 238, 208, 36), width=1)

    # Fonts
    f_display = load_font("readex_pro_bold.ttf", 72)
    f_sub = load_font("ibm_plex_sans_arabic_semibold.ttf", 28)
    f_tag = load_font("ibm_plex_sans_arabic_bold.ttf", 18)
    f_chip = load_font("ibm_plex_sans_arabic_semibold.ttf", 18)
    f_small = load_font("ibm_plex_sans_arabic_medium.ttf", 16)
    f_row = load_font("ibm_plex_sans_arabic_medium.ttf", 14)
    f_card_title = load_font("readex_pro_bold.ttf", 22)

    # Brand icon on top-left of hero column
    left_x = 84
    if ICON_PATH.exists():
        icon = Image.open(ICON_PATH).convert("RGBA").resize((112, 112), Image.Resampling.LANCZOS)
        mask = Image.new("L", (112, 112), 0)
        ImageDraw.Draw(mask).rounded_rectangle((0, 0, 111, 111), radius=26, fill=255)
        draw.rounded_rectangle((left_x - 6, 80 - 6, left_x + 118, 80 + 118), radius=30, fill=(195, 148, 75, 50), outline=(245, 214, 150, 145), width=2)
        canvas.paste(icon, (left_x, 80), mask)
        draw = ImageDraw.Draw(canvas, "RGBA")

    # Symmetric fitted version pill beside icon
    pill_x = left_x + 136
    draw_fitted_pill(
        draw=draw,
        x=pill_x,
        y=92,
        text="v2.0.0  •  NATIVE KOTLIN 2.1",
        font=f_tag,
        fill=(112, 82, 32, 165),
        text_fill=(255, 245, 214, 255),
        outline=(243, 207, 138, 175),
        pad_x=20,
        pad_y=9,
    )

    draw.text((pill_x, 146), "NO SOURCE, NO TEXT  •  ZERO ADS", font=f_chip, fill=(178, 244, 216, 250))

    # Main Title & Subtitle
    draw.text((left_x, 222), "SAKINAH", font=f_display, fill=(252, 255, 252, 255))
    draw.text((left_x, 310), "Source-First Islamic Digital Library for Android", font=f_sub, fill=(224, 246, 236, 255))
    draw.text(
        (left_x, 358),
        "6-Module Clean Architecture  •  Jetpack Compose M3  •  Room  •  Media3 Audio",
        font=f_chip,
        fill=(206, 234, 223, 245),
    )

    # 4 Verified Pillar Chips
    chips = [
        ("114 Surahs", "Uthmani Mushaf"),
        ("97 Books", "Sahih Al-Bukhari"),
        ("57 Sections", "Sahih Muslim"),
        ("10 Sources", "HTTPS Allowlisted"),
    ]
    cx = left_x
    cy = 432
    for big, small in chips:
        cw = 204
        ch = 88
        draw.rounded_rectangle((cx, cy, cx + cw, cy + ch), radius=18, fill=(14, 42, 34, 232), outline=(118, 190, 163, 120), width=1)
        draw.text((cx + 18, cy + 16), big, font=f_card_title, fill=(255, 230, 172, 255))
        draw.text((cx + 18, cy + 50), small, font=f_small, fill=(222, 240, 232, 245))
        cx += cw + 16

    # Footer tagline (brightened for crisp WCAG AA legibility)
    draw.text((left_x, 552), "MIT Open Source  •  Offline Packs  •  WCAG AA Light / Dark / AMOLED", font=f_small, fill=(204, 232, 222, 245))

    # Right side: Premium Phone Frame Preview Card
    px1, py1, px2, py2 = 1036, 66, 1522, 574
    draw.rounded_rectangle((px1, py1, px2, py2), radius=34, fill=(10, 29, 23, 242), outline=(224, 185, 115, 150), width=2)
    draw.rounded_rectangle((px1 + 14, py1 + 14, px2 - 14, py2 - 14), radius=24, fill=(250, 247, 240, 255))

    # Inside Ivory Screen Mockup
    sx1, sy1, sx2 = px1 + 30, py1 + 30, px2 - 30
    # Emerald App Header inside phone
    draw.rounded_rectangle((sx1, sy1, sx2, sy1 + 96), radius=18, fill=(15, 91, 76, 255))
    draw.text((sx1 + 20, sy1 + 17), "SAKINAH v2.0", font=f_card_title, fill=(255, 255, 255, 255))
    draw.text((sx1 + 20, sy1 + 51), "Verified Islamic Knowledge Engine", font=f_small, fill=(216, 245, 233, 245))

    # Proof Card inside phone with symmetric pill & balanced bottom padding
    py_card = sy1 + 114
    card_h = 166
    draw.rounded_rectangle((sx1, py_card, sx2, py_card + card_h), radius=16, fill=(234, 243, 238, 255), outline=(15, 91, 76, 95), width=1)
    draw_fitted_pill(
        draw=draw,
        x=sx1 + 16,
        y=py_card + 16,
        text="SOURCE PROOF",
        font=f_row,
        fill=(15, 91, 76, 255),
        text_fill=(255, 255, 255, 255),
        pad_x=14,
        pad_y=6,
    )
    draw.text((sx1 + 16, py_card + 54), "Mandatory Citation Contract", font=f_chip, fill=(29, 43, 42, 255))
    draw.text((sx1 + 16, py_card + 82), "Every Quran ayah, hadith, tafsir, and", font=f_row, fill=(76, 94, 88, 255))
    draw.text((sx1 + 16, py_card + 105), "recitation ships with an allowlisted", font=f_row, fill=(76, 94, 88, 255))
    draw.text((sx1 + 16, py_card + 128), "HTTPS reference & takhrij proof.", font=f_row, fill=(15, 91, 76, 255))

    # Feature badges inside phone bottom (zero overflow, generous right margin)
    b_y = py_card + card_h + 16
    badges = [
        ("OFFLINE PACKS", "Quran, Bukhari & Muslim JSON"),
        ("MEDIA3 AUDIO", "Licensed CC0 Recitations"),
        ("PRIVACY FIRST", "Zero Ads  •  Zero Tracking"),
    ]
    for idx, (bt, bd) in enumerate(badges):
        by = b_y + idx * 52
        draw.rounded_rectangle((sx1, by, sx2, by + 43), radius=12, fill=(255, 252, 247, 255), outline=(218, 226, 218, 255), width=1)
        draw.ellipse((sx1 + 14, by + 16, sx1 + 26, by + 28), fill=(195, 148, 75, 255))
        draw.text((sx1 + 36, by + 12), f"{bt}  —  {bd}", font=f_row, fill=(29, 43, 42, 255))

    OUT_PATH.parent.mkdir(parents=True, exist_ok=True)
    WEBSITE_BANNER.parent.mkdir(parents=True, exist_ok=True)
    canvas.convert("RGB").save(OUT_PATH, "PNG", optimize=True)
    canvas.convert("RGB").save(WEBSITE_BANNER, "PNG", optimize=True)
    print(f"Saved banner: {OUT_PATH} ({OUT_PATH.stat().st_size} bytes)")


if __name__ == "__main__":
    main()
