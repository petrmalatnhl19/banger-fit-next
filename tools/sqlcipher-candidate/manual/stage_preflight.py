"""Stage the F6 launcher only in the disposable ARM64 instrumentation build."""
from pathlib import Path
import shutil

root = Path("core/data")
tests = root / "src/androidTest"
target = tests / "java/cz/banger/fit/data"
build = root / "build.gradle.kts"
manifest = tests / "AndroidManifest.xml"
activity = target / "PageSizeActivity.kt"
source = build.read_text()
anchor = '    namespace = "cz.banger.fit.data"'
if manifest.exists() or activity.exists() or source.count(anchor) != 1 or "testNamespace" in source:
    raise ValueError("Unexpected pre-existing test configuration")
fixture = (target / "JournalFreshKeyRestoreCandidateTest.kt").read_text()
if "fun androidPortableExportRestoresRoomRowAndPreservesSource()" not in fixture or "exportForTransfer" in fixture:
    raise ValueError("Manual transfer fixture cannot qualify for F6")
build.write_text(source.replace(anchor, anchor + '\n    testNamespace = "cz.banger.fit.data.f602"'))
shutil.copyfile(Path(__file__).with_name(activity.name), activity)
manifest.write_text("""<manifest xmlns:android="http://schemas.android.com/apk/res/android">
  <application android:label="Banger F6.02" android:allowBackup="false">
    <activity android:name="cz.banger.fit.data.PageSizeActivity" android:exported="true"
        android:theme="@android:style/Theme.Material.Light.NoActionBar">
      <intent-filter>
        <action android:name="android.intent.action.MAIN"/>
        <category android:name="android.intent.category.LAUNCHER"/>
      </intent-filter>
    </activity>
  </application>
</manifest>
""")
