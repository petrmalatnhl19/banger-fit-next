"""Collect the five pinned study notices before the disposable native tree is removed."""
import argparse
from pathlib import Path
from tempfile import TemporaryDirectory

from build_notice_study import build, read_source
from verify_notice_inventory import PREFIX, load_manifest

SOURCES = {
    "sqlcipher-android/LICENSE": "android/LICENSE",
    "sqlcipher-core/LICENSE.md": "core/LICENSE.md",
    "openssl/LICENSE.txt": "openssl-3.5.10/LICENSE.txt",
    "android-ndk/NOTICE": "android-ndk-r30/NOTICE",
    "android-ndk/NOTICE.toolchain": "android-ndk-r30/NOTICE.toolchain",
}
INVENTORY = Path(__file__).with_name("notice-inventory.json")


def collect(root, output, inventory=INVENTORY):
    if root.is_symlink() or not root.is_dir():
        raise ValueError("Invalid native build root")
    if set(load_manifest(inventory)) != {PREFIX + name for name in SOURCES}:
        raise ValueError("Native source mapping differs from the notice inventory")
    with TemporaryDirectory() as temp:
        for name, source in SOURCES.items():
            dest = Path(temp) / name
            dest.parent.mkdir(exist_ok=True)
            dest.write_bytes(read_source(root, source))
        return build(temp, inventory, output)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("root", type=Path)
    parser.add_argument("output", type=Path)
    args = parser.parse_args()
    print("PARTIAL_STUDY_ONLY RELEASE_HOLD SHA256", collect(args.root, args.output))
