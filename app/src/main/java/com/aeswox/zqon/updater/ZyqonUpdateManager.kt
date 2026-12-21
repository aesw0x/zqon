package com.aeswox.zqon.updater

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class GitHubReleaseAsset(
    val name: String,
    val downloadUrl: String,
)

sealed class UpdateResult {
    data object Checking : UpdateResult()
    data class UpdateAvailable(
        val version: String,
        val changelog: String,
        val downloadUrl: String,
    ) : UpdateResult()
    data object NoUpdate : UpdateResult()
    data class Error(val message: String) : UpdateResult()
}

sealed class UpdateDownloadState {
    data object Idle : UpdateDownloadState()
    data class Downloading(val progress: Float) : UpdateDownloadState()
    data object ReadyToInstall : UpdateDownloadState()
    data class Failed(val message: String) : UpdateDownloadState()
}

class ZyqonUpdateManager(private val context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var lastDownloadId: Long = -1L

    suspend fun checkForUpdates(
        owner: String = DEFAULT_REPO_OWNER,
        repo: String = DEFAULT_REPO_NAME,
    ): UpdateResult = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            val url = URL("https://api.github.com/repos/$owner/$repo/releases/latest")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8_000
                readTimeout = 8_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "zqon-android")
            }

            val code = conn.responseCode
            if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                return@withContext UpdateResult.NoUpdate
            }
            if (code !in 200..299) {
                return@withContext UpdateResult.Error("GitHub returned HTTP $code")
            }

            val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val json = JSONObject(body)
            val tagName = json.optString("tag_name").trim()
            if (tagName.isEmpty()) {
                return@withContext UpdateResult.NoUpdate
            }

            val latestVersion = tagName.removePrefix("v").removePrefix("V")
            val currentVersion = currentAppVersionName()
            if (!isNewerVersion(latestVersion, currentVersion)) {
                return@withContext UpdateResult.NoUpdate
            }

            val assetsJson = json.optJSONArray("assets")
            val assets = buildList {
                if (assetsJson != null) {
                    for (i in 0 until assetsJson.length()) {
                        val obj = assetsJson.optJSONObject(i) ?: continue
                        val name = obj.optString("name")
                        val downloadUrl = obj.optString("browser_download_url")
                        if (name.isNotEmpty() && downloadUrl.isNotEmpty()) {
                            add(GitHubReleaseAsset(name = name, downloadUrl = downloadUrl))
                        }
                    }
                }
            }

            val bestAsset = selectBestApkAsset(assets, Build.SUPPORTED_ABIS)
                ?: return@withContext UpdateResult.Error("No compatible APK found in release $tagName")

            val changelog = json.optString("body").ifBlank { "Bug fixes and improvements." }
            UpdateResult.UpdateAvailable(
                version = latestVersion,
                changelog = changelog,
                downloadUrl = bestAsset.downloadUrl,
            )
        } catch (e: Exception) {
            UpdateResult.Error(e.message ?: "Unable to reach GitHub")
        } finally {
            conn?.disconnect()
        }
    }

    fun downloadAndInstall(
        url: String,
        version: String,
        onProgress: (Float) -> Unit,
        onComplete: () -> Unit,
        onError: (String) -> Unit,
    ) {
        try {
            val downloadManager = appContext.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val targetDir = appContext.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            if (targetDir != null) {
                val oldFile = File(targetDir, UPDATE_FILE_NAME)
                if (oldFile.exists()) {
                    oldFile.delete()
                }
            }

            val request = DownloadManager.Request(Uri.parse(url))
                .setTitle("Downloading zqon v$version")
                .setDescription("Fetching update from GitHub Releases...")
                .setMimeType("application/vnd.android.package-archive")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalFilesDir(appContext, Environment.DIRECTORY_DOWNLOADS, UPDATE_FILE_NAME)

            val downloadId = downloadManager.enqueue(request)
            lastDownloadId = downloadId

            var receiverRegistered = false
            val onCompleteReceiver = object : BroadcastReceiver() {
                override fun onReceive(ctx: Context, intent: Intent) {
                    if (intent.action != DownloadManager.ACTION_DOWNLOAD_COMPLETE) return
                    val completedId = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L)
                    if (completedId != downloadId) return
                    if (receiverRegistered) {
                        receiverRegistered = false
                        runCatching { appContext.unregisterReceiver(this) }
                    }
                    val status = queryDownloadStatus(downloadManager, downloadId)
                    if (status == DownloadManager.STATUS_SUCCESSFUL) {
                        onComplete()
                        installDownloadedUpdate()
                    } else {
                        onError("Download failed. Please try again.")
                    }
                }
            }

            ContextCompat.registerReceiver(
                appContext,
                onCompleteReceiver,
                IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE),
                ContextCompat.RECEIVER_EXPORTED,
            )
            receiverRegistered = true

            scope.launch {
                var active = true
                try {
                    while (active) {
                        val query = DownloadManager.Query().setFilterById(downloadId)
                        downloadManager.query(query)?.use { cursor ->
                            if (!cursor.moveToFirst()) {
                                active = false
                                withContext(Dispatchers.Main) {
                                    onError("Download was cancelled.")
                                }
                            } else {
                                val statusIdx = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS)
                                val status = if (statusIdx >= 0) cursor.getInt(statusIdx) else DownloadManager.STATUS_FAILED
                                when (status) {
                                    DownloadManager.STATUS_SUCCESSFUL -> {
                                        active = false
                                    }
                                    DownloadManager.STATUS_FAILED -> {
                                        active = false
                                        withContext(Dispatchers.Main) {
                                            onError("Download failed. Check your connection and retry.")
                                        }
                                    }
                                    DownloadManager.STATUS_RUNNING -> {
                                        val downloadedIdx = cursor.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
                                        val totalIdx = cursor.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
                                        if (downloadedIdx >= 0 && totalIdx >= 0) {
                                            val downloaded = cursor.getLong(downloadedIdx)
                                            val total = cursor.getLong(totalIdx)
                                            if (total > 0L) {
                                                val progress = (downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                                                withContext(Dispatchers.Main) {
                                                    onProgress(progress)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } ?: run {
                            active = false
                        }
                        if (active) delay(150L)
                    }
                } finally {
                    if (receiverRegistered) {
                        receiverRegistered = false
                        runCatching { appContext.unregisterReceiver(onCompleteReceiver) }
                    }
                }
            }
        } catch (e: Exception) {
            onError(e.message ?: "Unable to start download")
        }
    }

    fun installDownloadedUpdate() {
        val downloadId = lastDownloadId
        if (downloadId == -1L) return

        if (!appContext.packageManager.canRequestPackageInstalls()) {
            val permissionIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${appContext.packageName}"),
            ).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            appContext.startActivity(permissionIntent)
            return
        }

        val downloadManager = appContext.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val uri = downloadManager.getUriForDownloadedFile(downloadId) ?: return

        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION
        }
        appContext.startActivity(installIntent)
    }

    private fun currentAppVersionName(): String = runCatching {
        appContext.packageManager.getPackageInfo(appContext.packageName, 0).versionName ?: "0.0.0"
    }.getOrDefault("0.0.0")

    private fun queryDownloadStatus(downloadManager: DownloadManager, downloadId: Long): Int {
        val query = DownloadManager.Query().setFilterById(downloadId)
        downloadManager.query(query)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS)
                if (idx >= 0) return cursor.getInt(idx)
            }
        }
        return DownloadManager.STATUS_FAILED
    }

    companion object {
        const val DEFAULT_REPO_OWNER = "aesw0x"
        const val DEFAULT_REPO_NAME = "zqon"
        private const val UPDATE_FILE_NAME = "zqon-update.apk"

        fun isNewerVersion(latest: String, current: String): Boolean {
            val latestParts = parseVersionParts(latest)
            val currentParts = parseVersionParts(current)
            val count = maxOf(latestParts.size, currentParts.size)
            for (i in 0 until count) {
                val l = latestParts.getOrElse(i) { 0 }
                val c = currentParts.getOrElse(i) { 0 }
                if (l > c) return true
                if (l < c) return false
            }
            return false
        }

        private fun parseVersionParts(raw: String): List<Int> =
            raw.trim()
                .removePrefix("v")
                .removePrefix("V")
                .substringBefore('-')
                .substringBefore('+')
                .split('.')
                .mapNotNull { it.trim().toIntOrNull() }

        fun selectBestApkAsset(
            assets: List<GitHubReleaseAsset>,
            supportedAbis: Array<String>,
        ): GitHubReleaseAsset? {
            val apkAssets = assets.filter { it.name.endsWith(".apk", ignoreCase = true) }
            if (apkAssets.isEmpty()) return null

            for (abi in supportedAbis) {
                val exact = apkAssets.firstOrNull { it.name.contains(abi, ignoreCase = true) }
                if (exact != null) return exact
            }
            return apkAssets.firstOrNull { it.name.contains("universal", ignoreCase = true) }
                ?: apkAssets.firstOrNull()
        }

        fun cleanReleaseChangelog(raw: String): String {
            val markers = listOf(
                "### Which APK should I download?",
                "### 📦 Packages",
                "### Packages",
            )
            var result = raw
            for (marker in markers) {
                val idx = result.indexOf(marker)
                if (idx != -1) {
                    result = result.substring(0, idx)
                }
            }
            return result.trim()
        }
    }
}
