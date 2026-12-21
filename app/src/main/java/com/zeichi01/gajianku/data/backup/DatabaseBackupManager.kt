package com.zeichi01.gajianku.data.backup

import android.content.Context
import android.net.Uri
import android.database.sqlite.SQLiteDatabase
import com.zeichi01.gajianku.data.local.AppDatabase
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object DatabaseBackupManager {
    suspend fun export(context: Context, destination: Uri): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val databaseFile = context.getDatabasePath("gajianku.db")
                AppDatabase.closeInstance()
                try {
                    context.contentResolver.openOutputStream(destination)?.use { output ->
                        databaseFile.inputStream().use { input -> input.copyTo(output) }
                    } ?: error("Lokasi tujuan tidak bisa dibuka")
                    Unit
                } finally {
                    AppDatabase.getInstance(context).openHelper.writableDatabase
                    Unit
                }
            }
        }

    suspend fun restore(context: Context, source: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val staged = File(context.cacheDir, "restore-staged.db")
            context.contentResolver.openInputStream(source)?.use { input ->
                staged.outputStream().use { output -> input.copyTo(output) }
            } ?: error("File backup tidak bisa dibuka")
            validateBackup(staged)

            val databaseFile = context.getDatabasePath("gajianku.db")
            AppDatabase.closeInstance()
            val rollback = File(context.cacheDir, "database-before-restore.db")
            databaseFile.copyTo(rollback, overwrite = true)
            try {
                File(databaseFile.path + "-wal").delete()
                File(databaseFile.path + "-shm").delete()
                staged.copyTo(databaseFile, overwrite = true)
                AppDatabase.getInstance(context).openHelper.writableDatabase
                Unit
            } catch (error: Throwable) {
                databaseFile.delete()
                rollback.copyTo(databaseFile, overwrite = true)
                AppDatabase.getInstance(context).openHelper.writableDatabase
                throw error
            } finally {
                staged.delete()
                rollback.delete()
            }
        }
    }

    private fun validateBackup(file: File) {
        require(file.length() >= 100) { "File backup kosong atau rusak" }
        val database = SQLiteDatabase.openDatabase(
            file.absolutePath,
            null,
            SQLiteDatabase.OPEN_READONLY
        )
        try {
            require(database.version == AppDatabase.DATABASE_VERSION) {
                "Versi backup tidak cocok dengan aplikasi ini"
            }
            val tables = mutableSetOf<String>()
            database.rawQuery(
                "SELECT name FROM sqlite_master WHERE type = 'table'",
                null
            ).use { cursor ->
                while (cursor.moveToNext()) tables += cursor.getString(0)
            }
            require(setOf("users", "expenses", "savings_targets").all(tables::contains)) {
                "File ini bukan backup GajianKu yang valid"
            }
            database.rawQuery("PRAGMA quick_check", null).use { cursor ->
                require(cursor.moveToFirst() && cursor.getString(0) == "ok") {
                    "Database backup tidak lolos pemeriksaan integritas"
                }
            }
        } finally {
            database.close()
        }
    }
}
