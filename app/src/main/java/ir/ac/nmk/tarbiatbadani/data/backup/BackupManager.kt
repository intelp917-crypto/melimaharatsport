package ir.ac.nmk.tarbiatbadani.data.backup

import android.content.Context
import android.net.Uri
import ir.ac.nmk.tarbiatbadani.data.local.AppDatabase
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import javax.inject.Inject
import javax.inject.Singleton

/**
 * پشتیبان‌گیری کامل و بازگردانی داده‌ها در قالب یک فایل ZIP.
 * بازگردانی امن است: فایل ابتدا کنار گذاشته می‌شود و در شروع بعدی اپ — پیش از
 * باز شدن دیتابیس — جایگزین می‌شود؛ بنابراین داده‌ها نیمه‌کاره بازنویسی نمی‌شوند.
 */
@Singleton
class BackupManager @Inject constructor(
    private val db: AppDatabase,
) {

    /** ساخت فایل ZIP از دیتابیس و عکس‌های دانش‌آموزان */
    fun buildZip(context: Context): File {
        val file = File(context.cacheDir, "tarbiat-badani-backup.zip")
        runCatching {
            db.openHelper.writableDatabase.query("PRAGMA wal_checkpoint(FULL)")?.use { it.moveToFirst() }
        }
        ZipOutputStream(BufferedOutputStream(FileOutputStream(file))).use { zip ->
            val dbFile = context.getDatabasePath(DB_NAME)
            if (dbFile.exists()) addFile(zip, dbFile, DB_NAME)
            val images = File(context.filesDir, IMAGES_DIR)
            images.listFiles()?.filter { it.isFile }?.forEach { image ->
                addFile(zip, image, "$IMAGES_DIR/${image.name}")
            }
        }
        return file
    }

    /** نوشتن پشتیبان در مقصد انتخابی کاربر (SAF) */
    fun writeTo(context: Context, target: Uri): Boolean = runCatching {
        val zip = buildZip(context)
        context.contentResolver.openOutputStream(target)?.use { output ->
            zip.inputStream().use { input -> input.copyTo(output) }
        } != null
    }.getOrDefault(false)

    private fun addFile(zip: ZipOutputStream, file: File, name: String) {
        zip.putNextEntry(ZipEntry(name))
        file.inputStream().use { it.copyTo(zip) }
        zip.closeEntry()
    }

    companion object {
        const val DB_NAME = "tarbiat_badani.db"
        private const val IMAGES_DIR = "images"
        private const val PENDING = "pending_backup.zip"

        /**
         * فایل پشتیبان انتخاب‌شده را برای بازگردانی در شروع بعدی اپ آماده می‌کند.
         * خروجی true یعنی فایل معتبر است و باید اپ بسته و دوباره باز شود.
         */
        fun stageRestore(context: Context, uri: Uri): Boolean = runCatching {
            val pending = File(context.filesDir, PENDING)
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(pending).use { output -> input.copyTo(output) }
            }
            val valid = pending.length() > 0 && containsDatabase(context, pending)
            if (!valid) pending.delete()
            valid
        }.getOrDefault(false)

        fun hasPendingRestore(context: Context): Boolean =
            File(context.filesDir, PENDING).exists()

        private fun containsDatabase(context: Context, zipFile: File): Boolean {
            ZipInputStream(zipFile.inputStream()).use { zip ->
                var entry = zip.nextEntry
                while (entry != null) {
                    if (!entry.isDirectory && entry.name.substringAfterLast('/') == DB_NAME) return true
                    entry = zip.nextEntry
                }
            }
            return false
        }

        /** پیش از باز شدن دیتابیس در شروع اپ صدا زده می‌شود. */
        fun applyPendingRestore(context: Context) {
            val pending = File(context.filesDir, PENDING)
            if (!pending.exists()) return
            runCatching {
                val dbFile = context.getDatabasePath(DB_NAME)
                dbFile.parentFile?.mkdirs()
                listOf("", "-wal", "-shm").forEach { suffix ->
                    File(dbFile.absolutePath + suffix).delete()
                }
                val imagesDir = File(context.filesDir, IMAGES_DIR)
                ZipInputStream(pending.inputStream()).use { zip ->
                    var entry = zip.nextEntry
                    while (entry != null) {
                        if (!entry.isDirectory) {
                            val name = entry.name
                            if (name == DB_NAME) {
                                FileOutputStream(dbFile).use { out -> zip.copyTo(out) }
                            } else if (name.startsWith("$IMAGES_DIR/")) {
                                imagesDir.mkdirs()
                                val target = File(imagesDir, name.substringAfterLast('/'))
                                write(target, zip)
                            }
                        }
                        entry = zip.nextEntry
                    }
                }
            }
            pending.delete()
        }

        private fun write(target: File, input: InputStream) {
            FileOutputStream(target).use { out -> input.copyTo(out) }
        }
    }
}
