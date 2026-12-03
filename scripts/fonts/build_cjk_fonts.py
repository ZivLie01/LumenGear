"""LumenGear 中文 Web 字体切片脚本（v0.4.2 字体方案）。

做什么：
  1. 从各字体官方 GitHub Release 拉取原始字体（只按需下载用到的字重，已缓存则跳过）。
  2. 字符集 = GB2312 全部 6763 个汉字 + ASCII + 常用中英文标点 + 前端源码里出现的全部字符。
  3. 把每个字重切成若干 woff2 小分片，并生成带 unicode-range 的 @font-face：
     浏览器只下载当前页面实际用到的分片；GB2312 以外的生僻字自动回退到 Noto Sans SC。

用法（在仓库根目录）：
  python -m pip install --user fonttools brotli
  python scripts/fonts/build_cjk_fonts.py
  python scripts/fonts/build_cjk_fonts.py --cache D:/font-cache   # 自定义原始字体缓存目录

新增界面文案后如出现生僻字，重新运行本脚本即可把新字加入首个分片。
"""

from __future__ import annotations

import argparse
import shutil
import struct
import sys
import urllib.request
import zlib
from pathlib import Path

from fontTools import subset
from fontTools.ttLib import TTFont

ROOT = Path(__file__).resolve().parents[2]
FRONTEND_SRC = ROOT / "frontend" / "src"
OUT_FONT_DIR = FRONTEND_SRC / "assets" / "fonts" / "cjk"
OUT_CSS = FRONTEND_SRC / "styles" / "fonts-cjk.css"
DEFAULT_CACHE = Path(__file__).resolve().parent / ".cache"

CHUNK_SIZE = 320  # 每个分片的汉字数，约 60–110 KB / 片

# family: CSS 字体名；weight: CSS 字重（可以是范围，范围可避免浏览器合成假粗体）
FACES = [
    {
        "family": "LG Smiley Sans", "slug": "smiley", "weight": "100 900",
        "zip": "https://github.com/atelier-anchor/smiley-sans/releases/download/v2.0.1/smiley-sans-v2.0.1.zip",
        "entry": "SmileySans-Oblique.ttf",
    },
    {
        "family": "LG Glow Sans", "slug": "glow-400", "weight": "400",
        "zip": "https://github.com/welai/glow-sans/releases/download/v0.93/GlowSansSC-Normal-v0.93.zip",
        "entry": "GlowSansSC-Normal-Book.otf",
    },
    {
        "family": "LG Glow Sans", "slug": "glow-500", "weight": "500",
        "zip": "https://github.com/welai/glow-sans/releases/download/v0.93/GlowSansSC-Normal-v0.93.zip",
        "entry": "GlowSansSC-Normal-Medium.otf",
    },
    {
        "family": "LG Glow Sans", "slug": "glow-700", "weight": "600 700",
        "zip": "https://github.com/welai/glow-sans/releases/download/v0.93/GlowSansSC-Normal-v0.93.zip",
        "entry": "GlowSansSC-Normal-Bold.otf",
    },
    {
        "family": "LG Maple Mono CN", "slug": "maple-400", "weight": "400 500",
        "zip": "https://github.com/subframe7536/maple-font/releases/download/v7.9/MapleMono-CN.zip",
        "entry": "MapleMono-CN-Medium.ttf",
    },
    {
        "family": "LG Maple Mono CN", "slug": "maple-600", "weight": "600 700",
        "zip": "https://github.com/subframe7536/maple-font/releases/download/v7.9/MapleMono-CN.zip",
        "entry": "MapleMono-CN-Bold.ttf",
    },
]

OFL_SOURCE = {
    "zip": "https://github.com/subframe7536/maple-font/releases/download/v7.9/MapleMono-CN.zip",
    "entry": "LICENSE.txt",
}

PROJECTS = {
    "smiley": "得意黑 Smiley Sans — https://github.com/atelier-anchor/smiley-sans",
    "glow": "未来荧黑 Glow Sans SC — https://github.com/welai/glow-sans",
    "maple": "Maple Mono CN — https://github.com/subframe7536/maple-font",
}


# ---------------------------------------------------------------- 下载（HTTP Range 只取 ZIP 内单个文件）

def _get(url: str, rng: tuple[int, int] | None = None) -> tuple[bytes, dict]:
    headers = {"User-Agent": "LumenGear-font-builder"}
    if rng:
        headers["Range"] = f"bytes={rng[0]}-{rng[1]}"
    with urllib.request.urlopen(urllib.request.Request(url, headers=headers), timeout=60) as resp:
        return resp.read(), dict(resp.headers)


def _zip_index(url: str) -> dict[str, dict]:
    _, headers = _get(url, (0, 0))
    total = int(headers["Content-Range"].split("/")[-1])
    tail_start = max(0, total - 131072)
    tail, _ = _get(url, (tail_start, total - 1))
    pos = tail.rfind(b"PK\x05\x06")
    count, cd_size, cd_offset = struct.unpack_from("<HII", tail, pos + 10)
    if cd_offset >= tail_start:
        cd = tail[cd_offset - tail_start: cd_offset - tail_start + cd_size]
    else:
        cd, _ = _get(url, (cd_offset, cd_offset + cd_size - 1))
    index, p = {}, 0
    for _ in range(count):
        method, = struct.unpack_from("<H", cd, p + 10)
        comp, = struct.unpack_from("<I", cd, p + 20)
        n, x, c = struct.unpack_from("<HHH", cd, p + 28)
        offset, = struct.unpack_from("<I", cd, p + 42)
        name = cd[p + 46: p + 46 + n].decode("utf-8", "replace")
        index[name.split("/")[-1]] = {"method": method, "comp": comp, "offset": offset}
        p += 46 + n + x + c
    return index


_ZIP_CACHE: dict[str, dict] = {}


def fetch(zip_url: str, entry: str, cache: Path) -> Path:
    target = cache / entry
    if target.exists() and target.stat().st_size > 0:
        return target
    index = _ZIP_CACHE.setdefault(zip_url, _zip_index(zip_url))
    info = index[entry]
    blob, _ = _get(zip_url, (info["offset"], info["offset"] + 30 + 1024 + info["comp"]))
    n, x = struct.unpack_from("<HH", blob, 26)
    data = blob[30 + n + x: 30 + n + x + info["comp"]]
    raw = zlib.decompress(data, -zlib.MAX_WBITS) if info["method"] == 8 else data
    cache.mkdir(parents=True, exist_ok=True)
    target.write_bytes(raw)
    print(f"  下载 {entry} ({len(raw) / 1048576:.1f} MB)")
    return target


# ---------------------------------------------------------------- 字符集

def gb2312_hanzi() -> list[str]:
    chars = []
    for hi in range(0xB0, 0xF8):
        for lo in range(0xA1, 0xFF):
            try:
                chars.append(bytes([hi, lo]).decode("gb2312"))
            except UnicodeDecodeError:
                pass
    return chars


def ui_chars() -> set[str]:
    found: set[str] = set()
    for path in FRONTEND_SRC.rglob("*"):
        if path.suffix in {".vue", ".js", ".ts", ".css", ".html"} and "assets" not in path.parts:
            found.update(path.read_text(encoding="utf-8", errors="ignore"))
    index_html = ROOT / "frontend" / "index.html"
    if index_html.exists():
        found.update(index_html.read_text(encoding="utf-8", errors="ignore"))
    return {ch for ch in found if ord(ch) >= 0x20}


def base_chars() -> set[str]:
    chars = {chr(c) for c in range(0x20, 0x7F)}
    ranges = [(0x00A0, 0x00FF), (0x2010, 0x205E), (0x2190, 0x2193), (0x3000, 0x303F), (0xFF01, 0xFF5E)]
    for a, b in ranges:
        chars.update(chr(c) for c in range(a, b + 1))
    return chars


def build_chunks() -> list[list[str]]:
    first = sorted(base_chars() | ui_chars(), key=ord)
    used = set(first)
    rest = [ch for ch in gb2312_hanzi() if ch not in used]  # GB2312 一级（按拼音）在前，二级在后
    chunks = [first]
    for i in range(0, len(rest), CHUNK_SIZE):
        chunks.append(rest[i: i + CHUNK_SIZE])
    return chunks


def unicode_range(chars: list[str], cmap: set[int]) -> str:
    cps = sorted({ord(c) for c in chars} & cmap)
    parts, start, prev = [], None, None
    for cp in cps:
        if start is None:
            start = prev = cp
        elif cp == prev + 1:
            prev = cp
        else:
            parts.append((start, prev))
            start = prev = cp
    if start is not None:
        parts.append((start, prev))
    return ",".join(f"U+{a:X}" if a == b else f"U+{a:X}-{b:X}" for a, b in parts)


# ---------------------------------------------------------------- 主流程

def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--cache", type=Path, default=DEFAULT_CACHE, help="原始字体缓存目录")
    args = parser.parse_args()

    chunks = build_chunks()
    print(f"字符集：{sum(len(c) for c in chunks)} 字，{len(chunks)} 个分片（首片 {len(chunks[0])} 字）")

    if OUT_FONT_DIR.exists():
        shutil.rmtree(OUT_FONT_DIR)
    OUT_FONT_DIR.mkdir(parents=True)

    css = [
        "/* 由 scripts/fonts/build_cjk_fonts.py 生成，请勿手改。重新生成：python scripts/fonts/build_cjk_fonts.py */",
        "/* 字体均为 SIL OFL 1.1 授权，见 ../assets/fonts/cjk/FONT-LICENSES.md */",
    ]
    licenses: dict[str, str] = {}
    total_bytes = 0

    for face in FACES:
        src = fetch(face["zip"], face["entry"], args.cache)
        font = TTFont(src, lazy=True)
        cmap = set(font.getBestCmap().keys())
        name = font["name"]
        group = face["slug"].split("-")[0]
        if group not in licenses:
            copyright_ = name.getDebugName(0) or ""
            licenses[group] = copyright_
        font.close()

        face_dir = OUT_FONT_DIR / face["slug"]
        face_dir.mkdir()
        face_bytes = 0
        for i, chunk in enumerate(chunks):
            ur = unicode_range(chunk, cmap)
            if not ur:
                continue
            out = face_dir / f"{face['slug']}-{i:02d}.woff2"
            subset.main([
                str(src),
                f"--unicodes={ur}",
                "--flavor=woff2",
                "--layout-features=*",
                "--desubroutinize",
                f"--output-file={out}",
            ])
            face_bytes += out.stat().st_size
            rel = f"../assets/fonts/cjk/{face['slug']}/{out.name}"
            css.append(
                f'@font-face{{font-family:"{face["family"]}";font-style:normal;font-weight:{face["weight"]};'
                f'font-display:swap;src:url("{rel}") format("woff2");unicode-range:{ur};}}'
            )
        total_bytes += face_bytes
        print(f"  {face['slug']:<10} {face_bytes / 1024:>8.0f} KB")

    OUT_CSS.write_text("\n".join(css) + "\n", encoding="utf-8")

    ofl = fetch(OFL_SOURCE["zip"], OFL_SOURCE["entry"], args.cache).read_text(encoding="utf-8")
    ofl_body = ofl[ofl.find("This Font Software is licensed"):] if "This Font Software is licensed" in ofl else ofl
    lines = [
        "# LumenGear 内置中文字体授权说明",
        "",
        "以下字体按 SIL Open Font License 1.1 随本项目分发，仅做字符子集与 woff2 格式转换（未修改字形），",
        "子集文件沿用原字体名称之外的内部名称（LG ...），不单独出售。",
        "",
    ]
    for group, copyright_ in licenses.items():
        lines += [f"- {PROJECTS[group]}", f"  - {copyright_}"]
    lines += ["", "---", "", "```text", ofl_body.strip(), "```", ""]
    (OUT_FONT_DIR / "FONT-LICENSES.md").write_text("\n".join(lines), encoding="utf-8")

    print(f"完成：共 {total_bytes / 1048576:.1f} MB（浏览器只按页面用字下载其中几个分片）")
    print(f"CSS：{OUT_CSS.relative_to(ROOT)}")


if __name__ == "__main__":
    sys.exit(main())
