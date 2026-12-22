#!/usr/bin/env python3
"""Run every compat module. Usage: run.py <mods dir> <build-data dir>
Regenerates <build-data>/data (assets/ is left alone: quest art lives there)."""
import importlib.util, json, os, shutil, sys
sys.path.insert(0, os.path.dirname(__file__))
from core import Gen

mods_dir, out = sys.argv[1], sys.argv[2]
shutil.rmtree(os.path.join(out, "data"), ignore_errors=True)
g = Gen(mods_dir, out)
mdir = os.path.join(os.path.dirname(__file__), "modules")
report = []
for f in sorted(os.listdir(mdir)):
    if not f.endswith(".py"):
        continue
    spec = importlib.util.spec_from_file_location(f[:-3], os.path.join(mdir, f))
    mod = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(mod)
    missing = [m for m in getattr(mod, "REQUIRES", []) if m not in g.loaded]
    if missing:
        report.append(f"SKIP {f}: missing {', '.join(missing)}")
        continue
    before = len(g.written)
    mod.build(g)
    report.append(f"ok   {f}: {len(g.written) - before} recipes")
json.dump(sorted(g.written), open(os.path.join(out, "recipes_written.json"), "w", encoding="utf-8", newline="\n"), indent=1)
print("\n".join(report))
print(f"{len(g.written)} recipes total")
