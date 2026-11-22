package com.example.util

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

object ApkShareHelper {

    /**
     * Extracts and shares the Hyper-LuX A&O application package as a standalone .apk file
     * with external apps (Bluetooth, messaging, Drive, Nearby Share, email, etc.).
     */
    fun shareSelfApk(context: Context) {
        sharePackageApk(
            context = context,
            packageName = context.packageName,
            customFileName = "HyperLux_AO_Security_Suite.apk"
        )
    }

    /**
     * Extracts any installed application's APK and shares it using a secure FileProvider content URI.
     */
    fun sharePackageApk(context: Context, packageName: String, customFileName: String? = null) {
        try {
            val pm = context.packageManager
            val appInfo = pm.getApplicationInfo(packageName, 0)
            val sourceApk = File(appInfo.sourceDir)
            if (!sourceApk.exists()) {
                Toast.makeText(context, "No se encontró el archivo APK en el dispositivo", Toast.LENGTH_SHORT).show()
                return
            }

            val apkDir = File(context.cacheDir, "apks").apply { mkdirs() }
            val cleanName = (customFileName ?: "${packageName.substringAfterLast('.')}.apk")
                .replace(" ", "_")
                .replace("/", "_")
            val targetApk = File(apkDir, cleanName)

            // Copy base.apk to shareable cache directory
            FileInputStream(sourceApk).use { input ->
                FileOutputStream(targetApk).use { output ->
                    input.copyTo(output)
                }
            }

            val authority = "${context.packageName}.fileprovider"
            val apkUri = FileProvider.getUriForFile(
                context,
                authority,
                targetApk
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/vnd.android.package-archive"
                putExtra(Intent.EXTRA_STREAM, apkUri)
                putExtra(Intent.EXTRA_SUBJECT, "Instalador APK: ${appInfo.loadLabel(pm)}")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Instalador APK de ${appInfo.loadLabel(pm)} exportado por Hyper-LuX A&O.\nPuedes instalarlo directamente en cualquier dispositivo Android."
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooser = Intent.createChooser(shareIntent, "Compartir archivo APK con...").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            Toast.makeText(context, "Preparando instalador APK para compartir...", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Error al preparar APK: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
