"""Where this instance and its Prism data folder live. Every tool takes its paths from here.

The instance is the folder that holds convergence-src. Prism's data folder is two levels above it
(<data>/instances/<instance>); set PRISM_DATA if the repo is cloned somewhere else. In a git worktree, set PACK_MODS
to the live instance's mods folder (the worktree holds only the tracked jars).
"""
import glob, os

HERE = os.path.dirname(os.path.abspath(__file__))
INST = os.path.dirname(HERE)
PRISM = os.environ.get("PRISM_DATA") or os.path.dirname(os.path.dirname(INST))
MODS = os.environ.get("PACK_MODS") or os.path.join(INST, "minecraft", "mods")
LIBS = os.path.join(PRISM, "libraries")
VANILLA = os.path.join(LIBS, "com", "mojang", "minecraft", "1.21.1", "minecraft-1.21.1-client.jar")
NEOFORGE = glob.glob(os.path.join(glob.escape(LIBS), "net", "neoforged", "neoforge", "21.1.268", "*universal*.jar"))
CACHE = os.path.join(HERE, ".cache")


def need_vanilla():
    if not os.path.exists(VANILLA):
        raise SystemExit(f"Minecraft client jar not found: {VANILLA}\n"
                         "Launch the instance once in Prism, or set PRISM_DATA to Prism's data folder.")
    return VANILLA
