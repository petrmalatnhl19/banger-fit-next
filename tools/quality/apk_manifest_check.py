"""Strict APK manifest policy for the 06C foundation; revisit on intended feature changes."""
import argparse
from pathlib import Path
import xml.etree.ElementTree as ET

A = "{http://schemas.android.com/apk/res/android}"
BASE = "cz.banger.fit.next"
IDS = {"debug": BASE + ".dev", "qa": BASE + ".qa", "release": BASE}
COMPONENTS = {"activity", "activity-alias", "provider", "receiver", "service"}


def validate(root, variant):
    errors = []
    package = IDS[variant]
    internal = package + ".DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"
    if root.tag != "manifest" or root.get("package") != package:
        errors.append("Unexpected package or manifest root")
    if A + "sharedUserId" in root.attrib:
        errors.append("Unexpected shared UID")
    if root.findall("queries"):
        errors.append("Unexpected package visibility queries")
    sdk = root.findall("uses-sdk")
    if len(sdk) != 1 or sdk[0].get(A+"minSdkVersion") != "28" or sdk[0].get(A+"targetSdkVersion") != "36":
        errors.append("Unexpected SDK requirements")

    declared = root.findall("permission")
    requested = [n for n in root if n.tag.startswith("uses-permission")]
    if len(declared) > 1 or len(requested) > 1 or bool(declared) != bool(requested):
        errors.append("Unexpected permission declaration/request count")
    for n in declared:
        if n.get(A+"name") != internal or n.get(A+"protectionLevel") not in {"signature", "2", "0x2", "0x00000002"}:
            errors.append("Only the expected package-local signature permission is allowed")
    for n in requested:
        if n.tag != "uses-permission" or n.get(A+"name") != internal:
            errors.append("Unexpected requested permission: " + str(n.get(A+"name")))
    if root.findall("permission-tree") or root.findall("permission-group"):
        errors.append("Unexpected permission group/tree")

    apps = root.findall("application")
    if len(apps) != 1:
        return errors + ["Expected exactly one application"]
    app = apps[0]
    if app.get(A + "defaultToDeviceProtectedStorage", "false") != "false":
        errors.append("Unexpected device-protected default storage")
    if variant == "release" and app.findall("profileable"):
        errors.append("Unexpected release profiling declaration")
    for node in [app] + [child for child in app if child.tag in COMPONENTS]:
        if node.get(A + "directBootAware", "false") != "false":
            errors.append("Unexpected direct boot access: " + node.tag)
    for attr in ("allowBackup", "usesCleartextTraffic"):
        if app.get(A+attr) != "false":
            errors.append(attr + " must explicitly be false")
    for attr in ("backupAgent", "manageSpaceActivity"):
        if A + attr in app.attrib:
            errors.append("Unexpected application entry point: " + attr)
    for attr in ("restoreAnyVersion", "fullBackupOnly"):
        if app.get(A + attr, "false") != "false":
            errors.append("Unexpected backup flag: " + attr)
    expected_debug = "false" if variant == "release" else "true"
    if app.get(A+"debuggable", "false") != expected_debug:
        errors.append("Unexpected debuggable flag")
    if app.get(A+"networkSecurityConfig") is not None:
        errors.append("Unexpected network security configuration")
    if app.get(A+"testOnly", "false") != "false":
        errors.append("Unexpected testOnly flag")
    if root.findall("instrumentation"):
        errors.append("Instrumentation in application APK")

    seen = set()
    for c in app:
        if c.tag not in COMPONENTS:
            continue
        name = c.get(A+"name")
        key = (c.tag, name)
        if key in seen:
            errors.append("Duplicate component: " + str(key))
        seen.add(key)
        exported = c.get(A+"exported")
        if key == ("activity", BASE + ".MainActivity"):
            if exported != "true":
                errors.append("Launcher activity not exported")
            filters = c.findall("intent-filter")
            if len(filters) != 1 or [n.get(A+"name") for n in filters[0].findall("action")] != ["android.intent.action.MAIN"] or [n.get(A+"name") for n in filters[0].findall("category")] != ["android.intent.category.LAUNCHER"] or filters[0].findall("data"):
                errors.append("Unexpected launcher intent filters")
        elif key == ("provider", "androidx.startup.InitializationProvider"):
            if exported != "false" or c.get(A+"authorities") != package+".androidx-startup":
                errors.append("Unexpected AndroidX startup provider configuration")
            if (c.get(A + "grantUriPermissions", "false") != "false"
                    or c.findall("grant-uri-permission") or c.findall("path-permission")):
                errors.append("Unexpected startup provider delegation")
        elif key == ("receiver", "androidx.profileinstaller.ProfileInstallReceiver"):
            if exported != "true" or c.get(A+"permission") != "android.permission.DUMP":
                errors.append("Profile installer receiver must require DUMP permission")
        else:
            errors.append("Unexpected component: " + str(key))
    if ("activity", BASE + ".MainActivity") not in seen:
        errors.append("Missing launcher activity")
    return errors


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("variant", choices=IDS)
    parser.add_argument("manifest", type=Path)
    args = parser.parse_args()
    try:
        errors = validate(ET.parse(args.manifest).getroot(), args.variant)
    except (OSError, ET.ParseError) as exc:
        errors = ["Cannot read manifest: " + str(exc)]
    for error in errors:
        print(error)
    print(f"Manifest policy {args.variant}: {'FAIL' if errors else 'PASS'} ({len(errors)} errors)")
    return int(bool(errors))


if __name__ == "__main__":
    raise SystemExit(main())
