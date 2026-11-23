import os
import shutil
import numpy as np
from PIL import Image
from scipy.ndimage import label

OUT_DIR = "hust_assets_ready"
if os.path.exists(OUT_DIR):
    shutil.rmtree(OUT_DIR)
os.makedirs(OUT_DIR, exist_ok=True)

img_file = next(
    (f for f in os.listdir(".") if f.lower().endswith((".png", ".jpg", ".jpeg")) and "5b3700" in f),
    None,
)
if not img_file:
    raise FileNotFoundError("Khong tim thay file anh image_5b3700!")

img = Image.open(img_file).convert("RGBA")
w, h = img.size
print(f"Dang xu ly: {img_file} ({w} x {h} px)")

def remove_outer_white_bg(pil_img):
    arr = np.array(pil_img)
    rgb = arr[:, :, :3].astype(np.int16)
    is_white = (np.min(rgb, axis=2) > 232) & ((np.max(rgb, axis=2) - np.min(rgb, axis=2)) < 20)
    labeled, _ = label(is_white)
    border_labels = set(np.unique(labeled[0, :])) | set(np.unique(labeled[-1, :])) | set(np.unique(labeled[:, 0])) | set(np.unique(labeled[:, -1]))
    border_labels.discard(0)
    bg_mask = np.isin(labeled, list(border_labels))
    arr[bg_mask, 3] = 0
    return Image.fromarray(arr)

def export_part(crop_box, filename, scale=1.0, mask_top_right=False):
    part = img.crop(crop_box).convert("RGBA")
    if mask_top_right:
        arr = np.array(part)
        arr[:int(part.height * 0.16), int(part.width * 0.49):] = [255, 255, 255, 255]
        part = Image.fromarray(arr)
    clean = remove_outer_white_bg(part)
    bbox = clean.getbbox()
    if bbox:
        clean = clean.crop(bbox)
    if scale != 1.0:
        clean = clean.resize((int(round(clean.width * scale)), int(round(clean.height * scale))), Image.Resampling.LANCZOS)
    clean.save(f"{OUT_DIR}/{filename}")
    print(f"-> Xong: {filename} ({clean.width} x {clean.height} px)")

export_part((0, 0, int(w * 0.302), int(h * 0.568)), "playersprites_fox.png")
export_part((0, int(h * 0.568), int(w * 0.402), int(h * 0.880)), "boss_giai_tich.png", scale=1.5)
export_part((int(w * 0.402), int(h * 0.568), int(w * 0.702), int(h * 0.896)), "fireball_fx.png")
export_part((int(w * 0.302), 0, int(w * 0.695), int(h * 0.228)), "tileset_hust.png")
export_part((int(w * 0.302), int(h * 0.228), int(w * 0.702), int(h * 0.565)), "decor_hust.png")
export_part((0, int(h * 0.882), int(w * 0.818), h), "items_platforms.png", mask_top_right=True)
export_part((int(w * 0.702), int(h * 0.568), w, h), "hud_ui.png")

bg_area = img.crop((int(w * 0.705), 0, w, int(h * 0.565)))
gray = np.array(bg_area.convert("L"))
row_has_content = np.sum(gray < 238, axis=1) > (bg_area.width * 0.5)
spans, start = [], None
for y, val in enumerate(row_has_content):
    if val and start is None:
        start = y
    elif not val and start is not None:
        if y - start > 50:
            spans.append((start, y))
        start = None
if start is not None and len(row_has_content) - start > 50:
    spans.append((start, len(row_has_content)))

for idx, name in enumerate(["menubg.png", "grassbg1.png", "classroombg.png"]):
    if idx < len(spans):
        y1, y2 = spans[idx]
        sl = bg_area.crop((0, y1, bg_area.width, y2))
        g_sl = np.array(sl.convert("L"))
        xs = np.where(np.sum(g_sl < 238, axis=0) > (sl.height * 0.5))[0]
        if len(xs) > 0:
            sl = sl.crop((xs.min(), 0, xs.max() + 1, sl.height))
        sl.resize((1920, 1080), Image.Resampling.LANCZOS).save(f"{OUT_DIR}/{name}")
        print(f"-> Xong: {name} (1920 x 1080 px)")

print("\nHOAN TAT!")
