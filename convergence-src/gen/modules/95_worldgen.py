"""Biome cohesion: larger, domain-warped Lithostitched region cells (vanilla vs Nature's Spirit regions).
Static JSON lives in gen/static/ and is copied verbatim. Tectonic's own scales are in config/tectonic.json."""
import os, shutil
REQUIRES = ["lithostitched"]


def build(g):
    src = os.path.join(os.path.dirname(os.path.dirname(__file__)), "static", "lithostitched")
    shutil.copytree(src, os.path.join(g.out, "data", "lithostitched"), dirs_exist_ok=True)
