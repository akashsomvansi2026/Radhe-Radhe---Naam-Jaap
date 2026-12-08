"""Compose source artwork and authentic ADB captures, then audit and package them."""
import argparse
from hashlib import sha256
from html import escape
from html.parser import HTMLParser
import json
from pathlib import Path
import random
import subprocess
from tempfile import TemporaryDirectory
from zipfile import ZIP_DEFLATED, ZipFile

from PIL import Image, ImageChops, ImageDraw, ImageOps


ROOT = Path(__file__).resolve().parents[1]
PROJECT = ROOT.parent
ART = PROJECT / "app/src/main/res/drawable"
GOLD = "#FFC65C"
CREAM = "#FFF4E5"
PURPLE = "#310B45"
LOCALES = ("en-US", "hi-IN")
SCREENS = {
    "01-welcome": ("Begin your sadhana", "साधना की शुरुआत"),
    "02-home": ("Your daily sadhana", "आपकी दैनिक साधना"),
    "03-jaap": ("Count each Naam Jaap", "हर नाम जप गिनें"),
    "04-sankalp": ("Set a daily Sankalp", "दैनिक संकल्प लें"),
    "05-progress": ("See your progress", "साधना की प्रगति देखें"),
    "06-history": ("Revisit your Jaap history", "अपना जप इतिहास देखें"),
    "07-reminders": ("Make time for Jaap", "जप के लिए समय तय करें"),
    "08-audio": ("Listen to Radha Naam", "राधा नाम सुनें"),
}
FIELDS = {"title": 30, "short_description": 80, "full_description": 4000, "release_notes": 500}
SOURCE_ART = ("mala_ring.png", "lotus.png", "divine_halo.png")


class LocalPreviewLinks(HTMLParser):
    def __init__(self):
        super().__init__()
        self.paths = []

    def handle_starttag(self, tag, attributes):
        attribute = {"img": "src", "a": "href"}.get(tag)
        value = dict(attributes).get(attribute)
        if value and not value.startswith(("#", "https://")):
            self.paths.append(value)


def open_image(path):
    with Image.open(path) as source:
        return source.copy()


def element(canvas, name, center, size, opacity=1):
    artwork = open_image(ART / name).convert("RGBA")
    artwork = ImageOps.contain(artwork.crop(artwork.getbbox()), size, Image.Resampling.LANCZOS)
    if opacity != 1:
        artwork.putalpha(artwork.getchannel("A").point(lambda value: round(value * opacity)))
    x = center[0] - artwork.width // 2
    y = center[1] - artwork.height // 2
    canvas.paste(artwork, (x, y), artwork)


def backdrop(size, center, radius, *, pink=False):
    width, height = size
    small = Image.new("RGB", (width // 4, height // 4))
    center_color = (117, 19, 85) if pink else (85, 20, 105)
    edge_color = (28, 5, 41)
    pixels = []
    for y in range(small.height):
        for x in range(small.width):
            distance = (((x * 4 - center[0]) / radius) ** 2 + ((y * 4 - center[1]) / radius) ** 2) ** 0.5
            weight = max(0, 1 - distance) ** 1.6
            pixels.append(tuple(round(dark + (light - dark) * weight) for dark, light in zip(edge_color, center_color)))
    small.putdata(pixels)
    return small.resize(size, Image.Resampling.BICUBIC)


def stars(canvas, start, end, count, seed):
    randomizer = random.Random(seed)
    ink = ImageDraw.Draw(canvas, "RGBA")
    for _ in range(count):
        x = randomizer.randrange(start[0], end[0])
        y = randomizer.randrange(start[1], end[1])
        r = randomizer.choice((1, 1, 2))
        ink.ellipse((x-r, y-r, x+r, y+r), fill=(255, 198, 92, randomizer.randrange(25, 135)))


def emblem(canvas, center, diameter):
    element(canvas, "divine_halo.png", center, (diameter, diameter), .65)
    ring = round(diameter * .85)
    element(canvas, "mala_ring.png", center, (ring, ring))
    petals = round(diameter * .54)
    element(canvas, "lotus.png", (center[0], center[1] + 3), (petals, petals))


def raw_path(locale, screen):
    return ROOT / "screenshots/original" / locale / f"{screen}.png"


def app_rect(raw):
    width, height = raw.size
    scale = min(936 / width, 1516 / height)
    target = round(width * scale), round(height * scale)
    return ((1080 - target[0]) // 2, 320 + (1516 - target[1]) // 2, *target)


def screen_card(raw, index):
    canvas = backdrop((1080, 1920), (540, 255), 1500, pink=True)
    element(canvas, "divine_halo.png", (540, 540), (1390, 1390), .35)
    stars(canvas, (25, 115), (1055, 1880), 125, 51 + index)
    element(canvas, "lotus.png", (540, 67), (76, 61))
    x, y, width, height = app_rect(raw)
    ink = ImageDraw.Draw(canvas, "RGBA")
    ink.rounded_rectangle((x-10, y-10, x+width+9, y+height+9), 13, fill=(11, 3, 20, 225),
                          outline=(255, 198, 92, 150), width=2)
    canvas.paste(raw.convert("RGB").resize((width, height), Image.Resampling.LANCZOS), (x, y))
    ink.line((493, 1869, 587, 1869), fill=(255, 198, 92, 140), width=2)
    return canvas


def generate():
    branding = ROOT / "branding"
    branding.mkdir(exist_ok=True)
    icon = backdrop((512, 512), (256, 225), 382, pink=True)
    emblem(icon, (256, 258), 403)
    icon.convert("RGBA").save(branding / "play_store_icon.png", optimize=True)

    graphic = backdrop((1024, 500), (715, 240), 775, pink=True)
    element(graphic, "divine_halo.png", (805, 250), (515, 515), .30)
    stars(graphic, (40, 30), (984, 470), 140, 36)
    emblem(graphic, (790, 250), 354)
    ink = ImageDraw.Draw(graphic, "RGBA")
    for y in (145, 351):
        ink.line((170, y, 454, y), fill=(255, 198, 92, 130), width=1)
        ink.polygon([(312, y-4), (316, y), (312, y+4), (308, y)], fill=(255, 198, 92, 240))

    with TemporaryDirectory(prefix="radhe-typesetting-") as temp:
        jobs = []
        def job(value, size, minimum, width, height, color, bold=False):
            path = Path(temp) / f"text-{len(jobs)}.png"
            jobs.append(dict(text=value, size=size, minimum=minimum, width=width, height=height,
                             color=color, bold=bold, path=str(path)))
            return path

        feature_title = job("राधे राधे नाम जप", 76, 58, 534, 119, CREAM, True)
        feature_subtitle = job("भक्ति • संकल्प • साधना", 32, 29, 534, 62, GOLD)
        slides = []
        for index, locale in enumerate(LOCALES):
            for screen, names in SCREENS.items():
                raw = raw_path(locale, screen)
                if raw.is_file():
                    title = job(names[index], 72, 58, 984, 111, CREAM, True)
                    brand_text = "RADHE RADHE – NAAM JAAP" if index == 0 else "राधे राधे नाम जप"
                    brand = job(brand_text, 30, 28, 984, 63, GOLD, True)
                    slides.append((locale, screen, raw, title, brand))
        job_path = Path(temp) / "jobs.json"
        job_path.write_text(json.dumps(jobs, ensure_ascii=False), encoding="utf-8")
        subprocess.run(["powershell.exe", "-NoProfile", "-ExecutionPolicy", "Bypass", "-STA", "-File",
                        str(ROOT / "scripts/render_type.ps1"), str(job_path)], check=True)

        def place_text(canvas, path, position):
            label = open_image(path).convert("RGBA")
            canvas.paste(label, position, label)

        place_text(graphic, feature_title, (45, 164))
        place_text(graphic, feature_subtitle, (45, 280))
        graphic.save(branding / "feature_graphic.png", optimize=True)
        for index, (locale, screen, raw, title, brand) in enumerate(slides):
            output = ROOT / "screenshots" / locale / f"{screen}.png"
            canvas = screen_card(open_image(raw), index)
            place_text(canvas, title, (48, 175))
            place_text(canvas, brand, (48, 113))
            canvas.save(output, optimize=True)


def inspect_png(path, dimensions, mode, maximum_bytes):
    with Image.open(path) as img:
        if img.format != "PNG" or img.size != dimensions or img.mode != mode or "transparency" in img.info:
            raise ValueError(f"{path.name} expected PNG {dimensions} {mode}, got {img.format} {img.size} {img.mode}")
        img.verify()
    if path.stat().st_size > maximum_bytes:
        raise ValueError(f"{path.name} exceeds {maximum_bytes:,} bytes")
    return f"{dimensions[0]} × {dimensions[1]}, {mode} PNG, {path.stat().st_size:,} bytes"


def write_preview(available):
    text = []
    for index, locale in enumerate(LOCALES):
        directory = ROOT / "listing" / locale
        values = {field: escape((directory / f"{field}.txt").read_text(encoding="utf-8").strip()) for field in FIELDS}
        shots = "".join(
            f'<figure><img src="../screenshots/{locale}/{screen}.png" alt="{escape(SCREENS[screen][index])}">'
            f'<figcaption>{escape(SCREENS[screen][index])}</figcaption></figure>' for screen in available[locale])
        if not shots:
            shots = "<p>ADB captures pending.</p>"
        text.append(f'<section id="{locale}" lang="{locale}"><h2>{values["title"]}</h2><p>{values["short_description"]}</p>'
                    f'<div class="gallery">{shots}</div><h3>{"About this app" if index == 0 else "ऐप के बारे में"}</h3>'
                    f'<p class="copy">{values["full_description"]}</p><h3>{"What’s new" if index == 0 else "नया क्या है"}</h3>'
                    f'<p>{values["release_notes"]}</p></section>')
    (ROOT / "preview/store_listing_preview.html").write_text("""<!doctype html>
<html lang="en"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>Radhe Radhe – Naam Jaap | Store listing preview</title>
<style>
*{box-sizing:border-box}body{margin:0;background:#fff9f0;color:#310b45;font:16px/1.55 system-ui,sans-serif}
header{background:#310b45;color:#fff4e5}main,.header{max-width:1100px;margin:auto;padding:28px}
.hero{width:100%;height:auto;border-radius:16px;display:block;margin-bottom:20px}
.app{display:flex;align-items:center;gap:20px}.icon{width:74px;height:74px;border-radius:17px}
h1,h2,h3{line-height:1.2}h1{margin:0;font-size:clamp(24px,4vw,40px)}
nav{display:flex;gap:18px;margin-top:16px}a{color:#920b64}nav a{color:#ffe5a8}
section{padding:25px 0;border-bottom:1px solid #f0d8b8}
.gallery{display:grid;grid-auto-flow:column;grid-auto-columns:min(66vw,230px);overflow:auto;gap:15px;padding:6px 0 16px}
figure{margin:0}figure img{width:100%;display:block;border-radius:12px}figcaption{padding-top:5px}
.copy{white-space:pre-line;max-width:72ch}footer{padding:22px 0}
</style><header><div class="header"><img class="hero" src="../branding/feature_graphic.png" alt="राधे राधे नाम जप">
<div class="app"><img class="icon" src="../branding/play_store_icon.png" alt=""><h1>Radhe Radhe – Naam Jaap</h1></div>
<nav aria-label="Listing language"><a href="#en-US">English (US)</a><a href="#hi-IN" lang="hi">हिंदी (भारत)</a></nav>
</div></header><main>""" + "".join(text) +
        '<footer><a href="../compliance/privacy_policy.html">Draft privacy policy</a></footer></main></html>\n', encoding="utf-8")


def validate_and_package():
    checks = []
    failures = []
    available = {locale: [] for locale in LOCALES}
    assets = []

    def check(label, action):
        try:
            checks.append(f"- PASS · {label} · {action()}")
            return True
        except (ValueError, OSError) as error:
            failures.append(f"- FAIL · {label} · {error}")
            return False

    def image_check(relative, size, mode, limit):
        path = ROOT / relative
        return check(relative, lambda: inspect_png(path, size, mode, limit))

    def count(path, maximum):
        value = path.read_text(encoding="utf-8").strip()
        units = len(value.encode("utf-16-le")) // 2
        if not 0 < units <= maximum:
            raise ValueError(f"{units} / {maximum} characters")
        return f"{units} / {maximum} characters"

    def compare(locale, screen):
        with Image.open(raw_path(locale, screen)) as raw:
            if raw.format != "PNG" or raw.width >= raw.height or raw.width < 480:
                raise ValueError(f"Unexpected portrait capture {raw.size} {raw.format}")
            x, y, width, height = app_rect(raw)
            original = raw.convert("RGB").resize((width, height), Image.Resampling.LANCZOS)
        with Image.open(ROOT / "screenshots" / locale / f"{screen}.png") as slide:
            embedded = slide.crop((x, y, x+width, y+height))
            if ImageChops.difference(original, embedded).getbbox():
                raise ValueError("UI pixels differ from the resized original")
        return f"uncropped UI matches original at {width} × {height}"

    image_check("branding/play_store_icon.png", (512, 512), "RGBA", 1_000_000)
    image_check("branding/feature_graphic.png", (1024, 500), "RGB", 15_000_000)
    for locale in LOCALES:
        for field, maximum in FIELDS.items():
            relative = f"listing/{locale}/{field}.txt"
            check(relative, lambda: count(ROOT / relative, maximum))
        for screen in SCREENS:
            relative = f"screenshots/{locale}/{screen}.png"
            if image_check(relative, (1080, 1920), "RGB", 8_000_000) and check(
                f"{locale}/{screen} capture integrity", lambda: compare(locale, screen)
            ):
                available[locale].append(screen)
        if not 2 <= len(available[locale]) <= 8:
            failures.append(f"- FAIL · {locale} phone screenshot count · {len(available[locale])} of required 2–8")
    write_preview(available)
    def preview_links():
        preview = ROOT / "preview/store_listing_preview.html"
        parser = LocalPreviewLinks()
        parser.feed(preview.read_text(encoding="utf-8"))
        missing = [path for path in parser.paths if not (preview.parent / path).is_file()]
        if missing:
            raise ValueError(f"Missing preview references {missing}")
        return f"{len(parser.paths)} relative links resolve"

    check("listing preview images and local links", preview_links)
    for relative in ("README.md", "listing/category_and_tags.md", "compliance/privacy_policy.html",
                     "compliance/data_safety.md", "compliance/app_content.md", "compliance/permissions_audit.md",
                     "compliance/licensing_checklist.md", "compliance/eduelite_migration_checklist.md",
                     "preview/store_listing_preview.html", "scripts/capture_screenshots.ps1",
                     "scripts/generate_assets.py", "scripts/render_type.ps1"):
        check(relative, lambda: count(ROOT / relative, 250_000))
    included = ["README.md", "branding/play_store_icon.png", "branding/feature_graphic.png",
                "listing/category_and_tags.md", "compliance/privacy_policy.html", "compliance/data_safety.md",
                "compliance/app_content.md", "compliance/permissions_audit.md", "compliance/licensing_checklist.md",
                "compliance/eduelite_migration_checklist.md", "preview/store_listing_preview.html",
                "scripts/capture_screenshots.ps1", "scripts/generate_assets.py", "scripts/render_type.ps1"]
    for locale in LOCALES:
        included.extend(f"listing/{locale}/{field}.txt" for field in FIELDS)
        included.extend(f"screenshots/{locale}/{screen}.png" for screen in available[locale])
        included.extend(raw_path(locale, screen).relative_to(ROOT).as_posix() for screen in available[locale])
    for relative in sorted(included):
        path = ROOT / relative
        if not path.is_file():
            continue
        entry = {"path": relative, "bytes": path.stat().st_size, "sha256": sha256(path.read_bytes()).hexdigest()}
        if path.suffix == ".png":
            with Image.open(path) as img:
                entry.update(width=img.width, height=img.height, mode=img.mode)
        assets.append(entry)
    report = [ "# Play Store asset validation", "", *failures, *checks, "",
               "## Manual review and publication gates", "",
               "See README for visual inspection, capture provenance and feature mapping.",
               "Confirm rights, privacy policy publication and EduElite transition items before submission.",
               "Phone images use the 9:16 ratio. The required minimum is two across device types, and this package aims at eight per locale.",
               "[Google Play preview assets](https://support.google.com/googleplay/android-developer/answer/9866151)", ""]
    (ROOT / "validation_report.md").write_text("\n".join(report), encoding="utf-8")
    manifest = dict(package="com.skysoftsolutions.localaiapp", version="2.0.0", versionCode=14,
                    assetChecksPassed=not failures, publicationClearance="pending", captures=available,
                    captureOrigin="ADB screencap of installed app", brandingSources=list(SOURCE_ART), files=assets)
    (ROOT / "asset_manifest.json").write_text(json.dumps(manifest, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    archive_path = PROJECT / "Radhe_Radhe_PlayStore_Assets.zip"
    with ZipFile(archive_path, "w", compression=ZIP_DEFLATED, compresslevel=6) as archive:
        for directory in ("screenshots/original/en-US", "screenshots/original/hi-IN", "screenshots/en-US", "screenshots/hi-IN"):
            archive.writestr(f"{ROOT.name}/{directory}/", "")
        for relative in [entry["path"] for entry in assets] + ["validation_report.md", "asset_manifest.json"]:
            archive.write(ROOT / relative, f"{ROOT.name}/{relative}")
    with ZipFile(archive_path) as archive:
        if archive.testzip() is not None:
            raise ValueError("Archive failed integrity checks")
    print(f"{len(checks)} passed, {len(failures)} failed; {archive_path}")
    return 1 if failures else 0


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--validate-only", action="store_true", help="Validate current assets and rebuild preview and ZIP")
    arguments = parser.parse_args()
    for locale in LOCALES:
        (ROOT / "screenshots" / locale).mkdir(parents=True, exist_ok=True)
        (ROOT / "screenshots/original" / locale).mkdir(parents=True, exist_ok=True)
    (ROOT / "preview").mkdir(exist_ok=True)
    if not arguments.validate_only:
        generate()
    raise SystemExit(validate_and_package())


if __name__ == "__main__":
    main()
