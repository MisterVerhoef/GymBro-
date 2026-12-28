package com.example.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.core.content.FileProvider
import androidx.core.content.pm.PackageInfoCompat
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.security.MessageDigest
import java.util.Locale
import java.util.concurrent.TimeUnit

private const val TAG = "InAppApkUpdater"
private const val UPDATES_DIR_NAME = "updates"

sealed interface ApkInstallState {
    data object Idle : ApkInstallState

    data class Downloading(
        val downloadedBytes: Long,
        val totalBytes: Long,
        val progress: Float?
    ) : ApkInstallState

    data object Verifying : ApkInstallState

    data class ReadyToInstall(
        val apkFilePath: String,
        val versionLabel: String,
        val sha256Verified: Boolean,
        val needsInstallPermission: Boolean
    ) : ApkInstallState

    data class SignatureMismatch(
        val installedFingerprint: String,
        val downloadedFingerprint: String,
        val apkFilePath: String,
        val versionLabel: String
    ) : ApkInstallState

    data class Error(val message: String) : ApkInstallState
}

/**
 * Downloads GitHub Release APKs directly into app-private cacheDir (zero storage permissions),
 * verifies SHA-256 checksum and signing-certificate compatibility against the installed app,
 * and hands the APK directly to Android's native Package Installer via FileProvider.
 */
class InAppApkUpdater(
    private val appContext: Context
) {
    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    fun canRequestPackageInstalls(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            appContext.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun getInstalledSigningFingerprintShort(): String {
        val first = readInstalledSigningDigests().firstOrNull() ?: return "onbekend"
        return formatShortFingerprint(first)
    }

    suspend fun downloadAndVerifyApk(
        release: ReleaseInfo,
        onProgress: (downloadedBytes: Long, totalBytes: Long, progress: Float?) -> Unit,
        onVerifying: () -> Unit
    ): ApkInstallState = withContext(Dispatchers.IO) {
        val downloadUrl = release.apkDownloadUrl?.takeIf { it.startsWith("https://", ignoreCase = true) }
            ?: return@withContext ApkInstallState.Error(
                "Deze GitHub Release bevat geen direct .apk-bestand."
            )

        val updatesDir = File(appContext.cacheDir, UPDATES_DIR_NAME).apply { mkdirs() }
        // Keep cache clean by removing older downloaded APKs
        updatesDir.listFiles()?.forEach { oldFile ->
            runCatching { oldFile.delete() }
        }

        val safeTag = release.tagName.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val targetFile = File(updatesDir, "GymBro-$safeTag.apk")
        val tempFile = File(updatesDir, "GymBro-$safeTag.apk.tmp")

        try {
            val request = Request.Builder()
                .url(downloadUrl)
                .header("User-Agent", "GymBro-Android")
                .header("Accept", "application/octet-stream")
                .build()

            val computedSha256 = httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext ApkInstallState.Error(
                        "Download mislukt (HTTP ${response.code}). Probeer het opnieuw."
                    )
                }
                val body = response.body
                    ?: return@withContext ApkInstallState.Error("Leeg antwoord ontvangen bij het downloaden.")

                val totalBytes = body.contentLength().takeIf { it > 0L } ?: release.apkSizeBytes
                val digest = MessageDigest.getInstance("SHA-256")
                var downloadedBytes = 0L
                var lastEmitTimeMs = 0L

                body.byteStream().use { input ->
                    FileOutputStream(tempFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            currentCoroutineContext().ensureActive()
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            digest.update(buffer, 0, read)
                            downloadedBytes += read

                            val now = System.currentTimeMillis()
                            if (now - lastEmitTimeMs >= 90L || (totalBytes > 0L && downloadedBytes >= totalBytes)) {
                                lastEmitTimeMs = now
                                val progress = if (totalBytes > 0L) {
                                    (downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
                                } else {
                                    null
                                }
                                onProgress(downloadedBytes, totalBytes, progress)
                            }
                        }
                        output.flush()
                    }
                }

                digest.digest().toHexLower()
            }

            if (targetFile.exists()) targetFile.delete()
            if (!tempFile.renameTo(targetFile)) {
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()
            }

            onVerifying()

            // Optional SHA-256 verification against release .sha256 file
            var sha256Verified = false
            val shaUrl = release.sha256AssetUrl?.takeIf { it.startsWith("https://", ignoreCase = true) }
            if (shaUrl != null) {
                val expectedSha = fetchExpectedSha256(shaUrl)
                if (expectedSha != null) {
                    if (!expectedSha.equals(computedSha256, ignoreCase = true)) {
                        targetFile.delete()
                        return@withContext ApkInstallState.Error(
                            "Integriteitscontrole mislukt (SHA-256 komt niet overeen). Download opnieuw."
                        )
                    }
                    sha256Verified = true
                }
            }

            // Inspect downloaded APK package & signing certificates before launching Android installer
            val archiveInfo = readArchivePackageInfo(targetFile.absolutePath)
                ?: run {
                    targetFile.delete()
                    return@withContext ApkInstallState.Error(
                        "Gedownloade APK kon niet worden gelezen. Probeer opnieuw te downloaden."
                    )
                }

            if (archiveInfo.packageName != appContext.packageName) {
                targetFile.delete()
                return@withContext ApkInstallState.Error(
                    "APK hoort bij een ander pakket (${archiveInfo.packageName}) en kan GymBro niet bijwerken."
                )
            }

            val installedInfo = readInstalledPackageInfo()
            if (installedInfo != null) {
                val installedCode = PackageInfoCompat.getLongVersionCode(installedInfo)
                val downloadedCode = PackageInfoCompat.getLongVersionCode(archiveInfo)
                if (downloadedCode < installedCode) {
                    targetFile.delete()
                    return@withContext ApkInstallState.Error(
                        "Deze APK heeft een lagere versionCode ($downloadedCode < $installedCode) en kan niet over je huidige versie heen worden geïnstalleerd."
                    )
                }
            }

            val installedDigests = readInstalledSigningDigests()
            val downloadedDigests = extractSigningDigests(archiveInfo)
            if (installedDigests.isNotEmpty() &&
                downloadedDigests.isNotEmpty() &&
                installedDigests.intersect(downloadedDigests).isEmpty()
            ) {
                return@withContext ApkInstallState.SignatureMismatch(
                    installedFingerprint = formatShortFingerprint(installedDigests.first()),
                    downloadedFingerprint = formatShortFingerprint(downloadedDigests.first()),
                    apkFilePath = targetFile.absolutePath,
                    versionLabel = release.cleanVersion
                )
            }

            ApkInstallState.ReadyToInstall(
                apkFilePath = targetFile.absolutePath,
                versionLabel = release.cleanVersion,
                sha256Verified = sha256Verified,
                needsInstallPermission = !canRequestPackageInstalls()
            )
        } catch (e: CancellationException) {
            runCatching { tempFile.delete() }
            throw e
        } catch (e: IOException) {
            runCatching { tempFile.delete() }
            Log.e(TAG, "Network/IO error downloading APK from $downloadUrl", e)
            ApkInstallState.Error("Download onderbroken door netwerkfout. Controleer je verbinding en probeer opnieuw.")
        } catch (e: Exception) {
            runCatching { tempFile.delete() }
            Log.e(TAG, "Unexpected error downloading/verifying APK", e)
            ApkInstallState.Error(e.localizedMessage ?: "Downloaden van update mislukt.")
        }
    }

    fun launchSystemInstaller(context: Context, apkFilePath: String): Boolean {
        val apkFile = File(apkFilePath)
        if (!apkFile.exists()) return false

        val apkUri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )

        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        return runCatching {
            context.startActivity(installIntent)
            true
        }.onFailure { err ->
            Log.e(TAG, "Failed to start Android Package Installer", err)
        }.getOrDefault(false)
    }

    fun openInstallUnknownAppsSettings(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        val intent = Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${context.packageName}")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.onFailure { err ->
            Log.e(TAG, "Failed to open ACTION_MANAGE_UNKNOWN_APP_SOURCES", err)
        }.getOrDefault(false)
    }

    private fun fetchExpectedSha256(url: String): String? {
        return runCatching {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "GymBro-Android")
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                parseSha256Hex(resp.body?.string().orEmpty())
            }
        }.getOrNull()
    }

    private fun readInstalledPackageInfo(): PackageInfo? {
        return runCatching {
            val pm = appContext.packageManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(
                    appContext.packageName,
                    PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNING_CERTIFICATES.toLong())
                )
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(appContext.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(appContext.packageName, PackageManager.GET_SIGNATURES)
            }
        }.getOrNull()
    }

    private fun readArchivePackageInfo(apkPath: String): PackageInfo? {
        return runCatching {
            val pm = appContext.packageManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageArchiveInfo(
                    apkPath,
                    PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNING_CERTIFICATES.toLong())
                )
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                @Suppress("DEPRECATION")
                pm.getPackageArchiveInfo(apkPath, PackageManager.GET_SIGNING_CERTIFICATES)
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageArchiveInfo(apkPath, PackageManager.GET_SIGNATURES)
            }
        }.getOrNull()
    }

    private fun readInstalledSigningDigests(): Set<String> {
        val info = readInstalledPackageInfo() ?: return emptySet()
        return extractSigningDigests(info)
    }

    private fun extractSigningDigests(info: PackageInfo): Set<String> {
        val sigBytesList: List<ByteArray> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val signingInfo = info.signingInfo
            val signers = signingInfo?.apkContentsSigners?.takeIf { it.isNotEmpty() }
                ?: signingInfo?.signingCertificateHistory
            signers?.map { it.toByteArray() }.orEmpty()
        } else {
            @Suppress("DEPRECATION")
            info.signatures?.map { it.toByteArray() }.orEmpty()
        }

        if (sigBytesList.isEmpty()) return emptySet()
        val digest = MessageDigest.getInstance("SHA-256")
        return sigBytesList.map { bytes ->
            digest.reset()
            digest.digest(bytes).toHexLower()
        }.toSet()
    }

    companion object {
        private val SHA256_REGEX = Regex("\\b([0-9a-fA-F]{64})\\b")

        fun parseSha256Hex(raw: String): String? =
            SHA256_REGEX.find(raw)?.groupValues?.getOrNull(1)?.lowercase(Locale.US)

        fun formatShortFingerprint(hex64: String): String {
            val clean = hex64.uppercase(Locale.US).take(16)
            return clean.chunked(2).joinToString(":")
        }

        private fun ByteArray.toHexLower(): String =
            joinToString(separator = "") { b -> "%02x".format(Locale.US, b) }
    }
}
