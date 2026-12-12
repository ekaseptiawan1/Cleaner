package com.cleaner.booster

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.net.InetAddress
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
        addText("Pembersih cache aman + pemeriksa jaringan", 14f, 0xFFB8C7DA.toInt())
        info = TextView(this).apply {
            text = "Siap. Tekan Pindai Cache untuk melihat ruang yang dapat dibersihkan."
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
        addButton("PINDAI CACHE") { scanCache() }
        addButton("BERSIHKAN CACHE APLIKASI INI") { clearOwnCache() }
        addButton("PERIKSA WIFI / DATA") { checkNetwork() }
        addButton("PENGATURAN PENYIMPANAN ANDROID") {
            try {
                startActivity(android.content.Intent(android.provider.Settings.ACTION_INTERNAL_STORAGE_SETTINGS))
            } catch (_: Exception) {
                startActivity(android.content.Intent(android.provider.Settings.ACTION_SETTINGS))
            }
        }
        addText("Android melindungi cache aplikasi lain. Aplikasi ini hanya menghapus cache miliknya sendiri. Untuk cache aplikasi lain, gunakan Pengaturan Penyimpanan Android. Pemeriksaan jaringan tidak dapat memperkuat sinyal radio atau menambah kecepatan paket internet.", 12f, 0xFF9EADC0.toInt())
        setContentView(root)
    }

    private fun cacheBytes(): Long {
        fun size(file: java.io.File?): Long =
            if (file == null || !file.exists()) 0L
            else if (file.isFile) file.length()
            else file.listFiles()?.sumOf { size(it) } ?: 0L
        return size(cacheDir) + size(externalCacheDir)
    }

    private fun readable(bytes: Long): String = when {
        bytes >= 1024L * 1024L -> "%.2f MB".format(bytes / 1048576.0)
        bytes >= 1024L -> "%.1f KB".format(bytes / 1024.0)
        else -> "$bytes byte"
    }

    private fun scanCache() {
        info.text = "Hasil pemindaian cache aplikasi ini: ${readable(cacheBytes())} dapat dibersihkan."
    }

    private fun clearOwnCache() {
        val amount = cacheBytes()
        if (amount == 0L) {
            info.text = "Cache aplikasi ini sudah kosong."
            return
        }
        cacheDir.listFiles()?.forEach { it.deleteRecursively() }
        externalCacheDir?.listFiles()?.forEach { it.deleteRecursively() }
        info.text = "Selesai. Cache aplikasi ini dibersihkan: ${readable(amount)}."
        Toast.makeText(this, "Cache aplikasi berhasil dibersihkan", Toast.LENGTH_SHORT).show()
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
            } catch (_: Exception) { "DNS gagal / tidak ada akses internet" }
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
