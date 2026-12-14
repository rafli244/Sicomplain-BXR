package com.example.benito_tia

import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.benito_tia.data.remote.RetrofitClient
import com.example.benito_tia.databinding.ActivityDetailBinding
import kotlinx.coroutines.launch

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBackDetail.setOnClickListener { finish() }

        val reportId = intent.getIntExtra(EXTRA_REPORT_ID, -1)
        if (reportId == -1) {
            Toast.makeText(this, "Laporan tidak ditemukan", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        lifecycleScope.launch {
            val entity = try {
                val response = RetrofitClient.api.getReports()
                if (response.isSuccessful) {
                    response.body().orEmpty().firstOrNull { it.id == reportId }
                } else {
                    null
                }
            } catch (e: Exception) {
                Toast.makeText(this@DetailActivity, "Gagal memuat detail: ${e.message}", Toast.LENGTH_SHORT).show()
                null
            }

            if (entity == null) {
                Toast.makeText(this@DetailActivity, "Data laporan tidak tersedia", Toast.LENGTH_SHORT).show()
                finish()
                return@launch
            }

            val dateText = entity.created_at.substringBefore("T")

            binding.tvDetailCategory.text = "Kategori: ${entity.category}"
            binding.tvDetailTitle.text = entity.title
            binding.tvDetailDate.text = "Tanggal Lapor: $dateText"
            binding.tvDetailLocation.text = entity.location.ifBlank { "Lokasi tidak dicantumkan" }
            binding.tvDetailDescription.text = entity.description.ifBlank { "Tidak ada deskripsi tambahan." }
            binding.tvDetailStatus.text = entity.status

            val statusColors = when (entity.status) {
                "Menunggu" -> Pair("#FFF4E5", "#B7791F")
                "Diproses" -> Pair("#E8F0FE", "#2563EB")
                "Selesai" -> Pair("#E8F5EE", "#218451")
                else -> Pair("#F1F5F9", "#64748B")
            }
            binding.tvDetailStatus.backgroundTintList = ColorStateList.valueOf(Color.parseColor(statusColors.first))
            binding.tvDetailStatus.setTextColor(Color.parseColor(statusColors.second))

            val imageRes = when {
                entity.category.contains("Jalan", ignoreCase = true) -> R.drawable.jalan_rusak
                entity.category.contains("Lampu", ignoreCase = true) -> R.drawable.street_light
                entity.category.contains("Drainase", ignoreCase = true) -> R.drawable.water_pollution
                else -> R.drawable.sicomplaintlogo
            }
            binding.ivDetailImage.setImageResource(imageRes)

            val location = entity.location.trim()
            binding.btnOpenMapWeb.visibility = if (location.isBlank()) View.GONE else View.VISIBLE
            binding.btnOpenMapWeb.setOnClickListener {
                val mapUrl = Uri.parse("https://www.openstreetmap.org/search").buildUpon()
                    .appendQueryParameter("query", location)
                    .build()
                WebViewActivity.open(this@DetailActivity, mapUrl.toString(), "Peta Lokasi Laporan")
            }

            binding.btnTrackStatus.setOnClickListener {
                Toast.makeText(
                    this@DetailActivity,
                    "Status saat ini: ${entity.status}",
                    Toast.LENGTH_SHORT
                ).show()
            }

            binding.btnShareDetail.setOnClickListener {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(
                        Intent.EXTRA_TEXT,
                        "Laporan SiComplaint\nJudul: ${entity.title}\nKategori: ${entity.category}\nLokasi: ${entity.location}\nStatus: ${entity.status}"
                    )
                }
                startActivity(Intent.createChooser(shareIntent, "Bagikan Laporan"))
            }

            binding.btnDeleteReport.setOnClickListener {
                AlertDialog.Builder(this@DetailActivity)
                    .setTitle("Hapus Laporan?")
                    .setMessage("Laporan \"${entity.title}\" akan dihapus permanen dari server.")
                    .setNegativeButton("Batal", null)
                    .setPositiveButton("Ya, Hapus") { _, _ ->
                        deleteReportFromServer(entity.id)
                    }
                    .show()
            }
        }
    }

    private fun deleteReportFromServer(reportId: Int) {
        binding.btnDeleteReport.isEnabled = false
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.deleteReport("eq.$reportId")
                if (response.isSuccessful) {
                    Toast.makeText(this@DetailActivity, "Laporan berhasil dihapus", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    binding.btnDeleteReport.isEnabled = true
                    Toast.makeText(this@DetailActivity, "Gagal menghapus: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                binding.btnDeleteReport.isEnabled = true
                Toast.makeText(this@DetailActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    companion object {
        private const val EXTRA_REPORT_ID = "REPORT_ID"

        fun open(context: Context, reportId: Int) {
            val intent = Intent(context, DetailActivity::class.java)
            intent.putExtra(EXTRA_REPORT_ID, reportId)
            context.startActivity(intent)
        }
    }
}
