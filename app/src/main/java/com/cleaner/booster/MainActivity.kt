package com.cleaner.booster

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.io.File
import java.net.InetAddress
import java.util.ArrayDeque
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private lateinit var info: TextView
    private val worker = Executors.newSingleThreadExecutor()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pad = (20 * resources.displayMetrics.density).toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
            setBackgroundColor(0xFF101827.toInt())
        }

        fun addText(value: String, size: Float, color: Int) {
            root.addView(TextView(this).apply {
                text = value
                textSize = size
                setTextColor(color)
                setPadding(0, 12, 0, 12)
            })
        }

        addText("ANDROID BOOSTER CLEANER", 24f, 0xFFFFFFFF.toInt())
        addText("Pembersih file sementara dan cache dengan aman", 14f, 0xFFB8C7DA.toInt())
        info = TextView(this).apply {
            text = "Siap. Pindai cache aplikasi ini atau buka pengaturan Android untuk mengelola cache aplikasi lain."
            textSize = 16f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(0, 18, 0, 18)
        }
        root.addView(info)

        fun addButton(label: String, action: () -> Unit) {
            root.addView(Button(this).apply {
                text = label
                setOnClickListener { action() }
            })
        }

        addButton("PINDAI CACHE APLIKASI INI") { scanCache() }
        addButton("BERSIHKAN CACHE APLIKASI INI") { clearOwnCache() }
        addButton("KELOLA CACHE SEMUA APLIKASI") { openAllAppsSettings() }
        addButton("BUKA PENGATURAN PENYIMPANAN") { openStorageSettings() }
        addButton("PERIKSA WIFI / DATA") { checkNetwork() }

        addText(
            "PENTING: Android melindungi folder privat dan cache internal aplikasi lain. Cleaner tidak dapat menghapusnya secara diam-diam. Untuk membersihkannya, buka daftar aplikasi Android, pilih aplikasi, masuk ke Penyimpanan, lalu pilih Hapus cache. Jangan pilih Hapus data jika tidak ingin menghapus data/login aplikasi. File pribadi seperti foto, video, dan dokumen tidak akan dihapus oleh tombol pembersihan cache.",
            12f,
            0xFF9EADC0.toInt()
        )
        setContentView(root)
    }

    private fun cacheDirectories(): List<File> =
        listOfNotNull(cacheDir, externalCacheDir)

    private fun directorySize(root: File?): Long {
        if (root == null || !root.exists()) return 0L
        var total = 0L
        val pending = ArrayDeque<File>()
        pending.add(root)

        while (pending.isNotEmpty()) {
            val current = pending.removeLast()
            try {
                if (current.isFile) {
                    total += current.length()
                } else {
                    current.listFiles()?.forEach { child ->
                        if (child.isDirectory) pending.add(child) else total += child.length()
                    }
                }
            } catch (_: SecurityException) {
                // Skip files that become inaccessible during the scan.
            }
        }
        return total
    }

    private fun cacheBytes(): Long = cacheDirectories().sumOf { directorySize(it) }

    private fun readable(bytes: Long): String = when {
        bytes >= 1024L * 1024L * 1024L -> "%.2f GB".format(bytes / 1073741824.0)
        bytes >= 1024L * 1024L -> "%.2f MB".format(bytes / 1048576.0)
        bytes >= 1024L -> "%.1f KB".format(bytes / 1024.0)
        else -> "$bytes byte"
    }

    private fun scanCache() {
        info.text = "Memindai cache aplikasi ini..."
        worker.execute {
            val amount = cacheBytes()
            runOnUiThread {
                info.text = "Cache milik Cleaner yang terdeteksi: ${readable(amount)}. Cache aplikasi lain tidak dapat dipindai dari sini karena perlindungan Android."
            }
        }
    }

    private fun clearOwnCache() {
        info.text = "Membersihkan cache aplikasi ini..."
        worker.execute {
            val before = cacheBytes()
            var allDeleted = true
            cacheDirectories().forEach { directory ->
                try {
                    directory.listFiles()?.forEach { child ->
                        if (!child.deleteRecursively()) allDeleted = false
                    }
                } catch (_: SecurityException) {
                    allDeleted = false
                }
            }
            runOnUiThread {
                val status = if (allDeleted) "selesai" else "sebagian file tidak dapat dihapus"
                info.text = "Pembersihan cache Cleaner $status. Ukuran sebelum dibersihkan: ${readable(before)}."
                Toast.makeText(this, "Pembersihan cache Cleaner $status", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun openAllAppsSettings() {
        val intent = Intent(Settings.ACTION_MANAGE_ALL_APPLICATIONS_SETTINGS)
        try {
            startActivity(intent)
        } catch (_: Exception) {
            openStorageSettings()
        }
    }

    private fun openStorageSettings() {
        val intent = Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS)
        try {
            startActivity(intent)
        } catch (_: Exception) {
            startActivity(Intent(Settings.ACTION_SETTINGS))
        }
    }

    private fun checkNetwork() {
        info.text = "Memeriksa koneksi..."
        worker.execute {
            val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val caps = cm.getNetworkCapabilities(cm.activeNetwork)
            val type = when {
                caps == null -> "Tidak terhubung"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "WiFi"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Data seluler"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
                else -> "Jaringan lain"
            }
            val validated = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
            val dns = try {
                val start = System.currentTimeMillis()
                InetAddress.getByName("one.one.one.one")
                "DNS berhasil (${System.currentTimeMillis() - start} ms)"
            } catch (_: Exception) {
                "DNS gagal / tidak ada akses internet"
            }
            runOnUiThread {
                info.text = "Jaringan: $type\nInternet terverifikasi Android: ${if (validated) "Ya" else "Tidak"}\n$dns"
            }
        }
    }

    override fun onDestroy() {
        worker.shutdownNow()
        super.onDestroy()
    }
}
