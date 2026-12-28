"""Stage the manual synthetic probe in an already prepared disposable ARM64 build."""
from pathlib import Path
import shutil

root = Path("core/data/src/androidTest")
target = root / "java/cz/banger/fit/data"
fixture = target / "JournalFreshKeyRestoreCandidateTest.kt"
source = fixture.read_text()
changes = (
    ("class JournalFreshKeyRestoreCandidateTest {\n"
     "    private val context = InstrumentationRegistry.getInstrumentation().targetContext",
     "class JournalFreshKeyRestoreCandidateTest(private val context: android.content.Context) {"),
    ("private fun verifyPortableRestore(", "internal fun verifyPortableRestore("),
    ("private fun readBoundedExport(", "internal fun readBoundedExport("),
    ("    @Test\n    fun androidPortableExportRestoresRoomRowAndPreservesSource() {",
     "    internal fun exportForTransfer(): ByteArray {"),
    ("            Log.i(\"BangerPublicVector\", Base64.encodeToString(second, Base64.NO_WRAP))",
     "            return first"),
)
for old, new in changes:
    if source.count(old) != 1:
        raise ValueError(f"Unexpected transfer fixture anchor {old}")
    source = source.replace(old, new)
manifest = root / "AndroidManifest.xml"
if manifest.exists() or (target / "TransferProbeActivity.kt").exists():
    raise ValueError("Existing manual fixture")
fixture.write_text(source)
shutil.copyfile(Path(__file__).with_name("TransferProbeActivity.kt"), target / "TransferProbeActivity.kt")
manifest.write_text("""<manifest xmlns:android="http://schemas.android.com/apk/res/android">
  <application android:label="Banger F5.15" android:allowBackup="false">
    <activity android:name="cz.banger.fit.data.TransferProbeActivity" android:exported="true">
      <intent-filter>
        <action android:name="android.intent.action.MAIN"/>
        <category android:name="android.intent.category.LAUNCHER"/>
      </intent-filter>
    </activity>
  </application>
</manifest>
""")
