import unittest
import xml.etree.ElementTree as ET
from apk_manifest_check import A, BASE, IDS, validate


def manifest(variant):
    package = IDS[variant]
    p = package + ".DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"
    debug = "false" if variant == "release" else "true"
    return ET.fromstring(f"""
<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="{package}">
  <uses-sdk android:minSdkVersion="28" android:targetSdkVersion="36"/>
  <permission android:name="{p}" android:protectionLevel="signature"/>
  <uses-permission android:name="{p}"/>
  <application android:allowBackup="false" android:usesCleartextTraffic="false" android:debuggable="{debug}">
    <activity android:name="{BASE}.MainActivity" android:exported="true">
      <intent-filter><action android:name="android.intent.action.MAIN"/>
        <category android:name="android.intent.category.LAUNCHER"/></intent-filter>
    </activity>
    <provider android:name="androidx.startup.InitializationProvider" android:exported="false" android:authorities="{package}.androidx-startup"/>
    <receiver android:name="androidx.profileinstaller.ProfileInstallReceiver" android:permission="android.permission.DUMP" android:exported="true"/>
  </application>
</manifest>""")


class ManifestPolicyTest(unittest.TestCase):
    def test_baseline_variants(self):
        for v in IDS:
            with self.subTest(v=v):
                self.assertEqual(validate(manifest(v), v), [])

    def test_shared_uid_and_package_queries(self):
        for v in IDS:
            r = manifest(v)
            r.set(A + "sharedUserId", "example.shared")
            self.assertTrue(validate(r, v))
            r = manifest(v)
            ET.SubElement(ET.SubElement(r, "queries"), "package", {A + "name": "example.other"})
            self.assertTrue(validate(r, v))

    def test_pre_unlock_access(self):
        for path in ("application", "application/provider", "application/activity", "application/receiver"):
            with self.subTest(path=path):
                r = manifest("qa")
                r.find(path).set(A + "directBootAware", "true")
                self.assertTrue(validate(r, "qa"))
        r = manifest("release")
        r.find("application").set(A + "defaultToDeviceProtectedStorage", "true")
        self.assertTrue(validate(r, "release"))

    def test_release_shell_profiling(self):
        r = manifest("release")
        ET.SubElement(r.find("application"), "profileable", {A + "shell": "true"})
        self.assertTrue(validate(r, "release"))

    def test_explicit_disabled_boot_flags(self):
        r = manifest("release")
        r.find("application/receiver").set(A + "directBootAware", "false")
        r.find("application").set(A + "defaultToDeviceProtectedStorage", "false")
        self.assertEqual(validate(r, "release"), [])

    def test_wrong_package(self):
        self.assertTrue(validate(manifest("qa"), "release"))

    def test_no_external_permission(self):
        r = manifest("qa")
        ET.SubElement(r, "uses-permission", {A+"name": "android.permission.INTERNET"})
        self.assertTrue(validate(r, "qa"))

    def test_signature_permission_must_be_signature(self):
        r = manifest("qa")
        r.find("permission").set(A+"protectionLevel", "normal")
        self.assertTrue(validate(r, "qa"))

    def test_backup_cleartext_must_be_explicit_false(self):
        for attr in ("allowBackup", "usesCleartextTraffic"):
            r = manifest("release")
            r.find("application").attrib.pop(A+attr)
            self.assertTrue(validate(r, "release"))
            r.find("application").set(A+attr, "true")
            self.assertTrue(validate(r, "release"))

    def test_release_cannot_be_debuggable(self):
        r = manifest("release")
        r.find("application").set(A+"debuggable", "true")
        self.assertTrue(validate(r, "release"))

    def test_no_test_activity_in_any_app_apk(self):
        for v in IDS:
            r = manifest(v)
            ET.SubElement(r.find("application"), "activity", {A+"name": "androidx.activity.ComponentActivity", A+"exported": "true"})
            self.assertTrue(validate(r, v))

    def test_profile_receiver_requires_system_permission(self):
        r = manifest("qa")
        r.find("application/receiver").attrib.pop(A+"permission")
        self.assertTrue(validate(r, "qa"))

    def test_provider_not_exported(self):
        r = manifest("qa")
        r.find("application/provider").set(A+"exported", "true")
        self.assertTrue(validate(r, "qa"))

    def test_unknown_component(self):
        r = manifest("release")
        ET.SubElement(r.find("application"), "service", {A+"name": BASE+".Unexpected", A+"exported": "false"})
        self.assertTrue(validate(r, "release"))

    def test_no_launcher_deep_link(self):
        r = manifest("release")
        ET.SubElement(r.find("application/activity/intent-filter"), "data", {A+"scheme": "https"})
        self.assertTrue(validate(r, "release"))

    def test_release_missing_debuggable_is_false(self):
        r = manifest("release")
        r.find("application").attrib.pop(A+"debuggable")
        self.assertEqual(validate(r, "release"), [])

    def test_missing_launcher_fails(self):
        r = manifest("qa")
        app = r.find("application")
        app.remove(app.find("activity"))
        self.assertTrue(validate(r, "qa"))

    def test_unreviewed_application_entry_points(self):
        for attr, value in (("backupAgent", ".Backup"), ("manageSpaceActivity", ".Manage"),
                            ("restoreAnyVersion", "true"), ("fullBackupOnly", "true")):
            root = manifest("release")
            root.find("application").set(A + attr, value)
            with self.subTest(attr=attr):
                self.assertTrue(validate(root, "release"))

    def test_no_startup_provider_delegation(self):
        for mode in ("grantUriPermissions", "grant-uri-permission", "path-permission"):
            root = manifest("release")
            provider = root.find("application/provider")
            if mode == "grantUriPermissions":
                provider.set(A + mode, "true")
            else:
                ET.SubElement(provider, mode, {A + "pathPrefix": "/"})
            with self.subTest(mode=mode):
                self.assertTrue(validate(root, "release"))
