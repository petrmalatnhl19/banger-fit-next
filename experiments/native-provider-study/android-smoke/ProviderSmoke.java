package cz.banger.providerstudy;

import android.app.Activity;
import android.app.Instrumentation;
import android.database.Cursor;
import android.os.Bundle;
import android.system.Os;
import android.system.OsConstants;
import java.io.File;
import java.nio.file.Files;
import java.security.SecureRandom;
import java.util.Arrays;
import net.zetetic.database.Logger;
import net.zetetic.database.NoopTarget;
import net.zetetic.database.sqlcipher.SQLiteDatabase;
import android.database.sqlite.SQLiteException;

/** Isolated synthetic probe; no network, accounts, or actual application database. */
public final class ProviderSmoke extends Instrumentation {
    @Override public void onCreate(Bundle arguments) {
        super.onCreate(arguments);
        start();
    }

    private static void require(boolean condition, String check) {
        if (!condition) throw new AssertionError(check);
    }

    private static String value(SQLiteDatabase database, String sql) {
        try (Cursor cursor = database.rawQuery(sql, (String[]) null)) {
            require(cursor.moveToFirst(), "query returned no result");
            return cursor.getString(0);
        }
    }

    private static SQLiteDatabase openExisting(File file, byte[] key) {
        return SQLiteDatabase.openDatabase(file.getAbsolutePath(), key, null,
            SQLiteDatabase.OPEN_READONLY, (database, error) -> { throw error; }, null);
    }

    @Override public void onStart() {
        Bundle result = new Bundle();
        File file = null;
        byte[] key = new byte[32];
        byte[] wrong = null;
        int code = Activity.RESULT_CANCELED;
        String stage = "initialization";
        try {
            stage = "runtime page size";
            long pageSize = Os.sysconf(OsConstants._SC_PAGESIZE);
            result.putLong("page_size", pageSize);
            require(pageSize == 16384, "requires real 16 KiB runtime");
            stage = "initialization";
            Logger.setTarget(new NoopTarget());
            System.loadLibrary("sqlcipher");
            new SecureRandom().nextBytes(key);
            file = File.createTempFile("provider-probe-", ".db", getTargetContext().getCacheDir());
            require(file.delete(), "fresh synthetic path");
            stage = "create/provider";
            try (SQLiteDatabase database = SQLiteDatabase.openOrCreateDatabase(file, key, null, (db, error) -> { throw error; }, null)) {
                String provider = value(database, "PRAGMA cipher_provider");
                String version = value(database, "PRAGMA cipher_provider_version");
                String cipher = value(database, "PRAGMA cipher_version");
                require("openssl".equalsIgnoreCase(provider), "unexpected crypto provider");
                require(version.startsWith("OpenSSL 3.5.10"), "unexpected crypto version");
                require(cipher.startsWith("4.22.0"), "unexpected SQLCipher version");
                database.execSQL("CREATE TABLE probe (v TEXT NOT NULL)");
                database.execSQL("INSERT INTO probe VALUES ('synthetic-only')");
                result.putString("provider", provider);
                result.putString("provider_version", version);
                result.putString("cipher_version", cipher);
            }
            stage = "encrypted header";
            byte[] original = Files.readAllBytes(file.toPath());
            require(original.length >= 16, "missing DB contents");
            require(!Arrays.equals(Arrays.copyOf(original, 16),
                "SQLite format 3\u0000".getBytes(java.nio.charset.StandardCharsets.US_ASCII)),
                "unexpected plaintext header");
            stage = "correct key reopen";
            try (SQLiteDatabase database = openExisting(file, key)) {
                require("synthetic-only".equals(value(database, "SELECT v FROM probe")), "record missing");
            }
            stage = "wrong key rejection";
            wrong = key.clone();
            wrong[0] ^= 1;
            boolean rejected = false;
            try (SQLiteDatabase database = openExisting(file, wrong)) {
                value(database, "SELECT v FROM probe");
            } catch (SQLiteException expected) {
                rejected = true;
            }
            require(rejected, "wrong key accepted");
            stage = "preservation";
            require(Arrays.equals(original, Files.readAllBytes(file.toPath())), "database modified");
            try (SQLiteDatabase database = openExisting(file, key)) {
                require("synthetic-only".equals(value(database, "SELECT v FROM probe")), "record lost");
            }
            result.putString("result", "PASS");
            code = Activity.RESULT_OK;
        } catch (Exception | AssertionError | LinkageError failure) {
            result.putString("result", "FAIL");
            result.putString("stage", stage);
            result.putString("error_class", failure.getClass().getName());
        } finally {
            Arrays.fill(key, (byte) 0);
            if (wrong != null) Arrays.fill(wrong, (byte) 0);
            if (file != null) {
                try {
                    SQLiteDatabase.deleteDatabase(file);
                } catch (RuntimeException cleanupFailure) {
                    code = Activity.RESULT_CANCELED;
                    result.putString("result", "FAIL");
                    result.putString("stage", "synthetic cleanup");
                    result.putString("error_class", cleanupFailure.getClass().getName());
                }
            }
            finish(code, result);
        }
    }
}
