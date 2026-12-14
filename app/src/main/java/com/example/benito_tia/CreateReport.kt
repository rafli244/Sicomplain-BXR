
package com.example.benito_tia

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import android.util.Log
import android.util.Log.e
import com.example.benito_tia.data.model.ReportRequest
import com.example.benito_tia.data.remote.RetrofitClient
class CreateReport : Fragment() {

    private lateinit var spinnerCategory: Spinner
    private lateinit var etLocation: EditText
    private lateinit var etDescription: EditText
    private lateinit var tvDescriptionCount: TextView
    private lateinit var btnSubmitReport: Button
    private lateinit var btnAddPhoto: View
    private lateinit var btnBack: ImageView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_create_report,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        spinnerCategory = view.findViewById(R.id.spinnerCategory)
        etLocation = view.findViewById(R.id.etLocation)
        etDescription = view.findViewById(R.id.etDescription)
        tvDescriptionCount = view.findViewById(R.id.tvDescriptionCount)
        btnSubmitReport = view.findViewById(R.id.btnSubmitReport)
        btnAddPhoto = view.findViewById(R.id.btnAddPhoto)
        btnBack = view.findViewById(R.id.btnBack)

        // Data kategori
        val categories = listOf(
            "Jalan Rusak",
            "Lampu Jalan",
            "Drainase",
            "Fasilitas Taman",
            "Tempat Sampah",
            "Lainnya"
        )

        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            categories
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinnerCategory.adapter = adapter

        // Tombol kembali
        btnBack.setOnClickListener {
            if (!parentFragmentManager.popBackStackImmediate()) {
                parentFragmentManager.beginTransaction()
                    .replace(R.id.fragmentContainer, Home())
                    .commit()
            }
        }

        // Penghitung karakter
        tvDescriptionCount.text =
            "${etDescription.text.length}/500"

        etDescription.addTextChangedListener(
            object : TextWatcher {

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) = Unit

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {
                    tvDescriptionCount.text =
                        "${s?.length ?: 0}/500"
                }

                override fun afterTextChanged(
                    s: Editable?
                ) = Unit
            }
        )

        // Tombol tambah foto
        btnAddPhoto.setOnClickListener {
            Toast.makeText(
                requireContext(),
                "Pemilihan foto akan dihubungkan ke galeri",
                Toast.LENGTH_SHORT
            ).show()
        }

        // Tombol simpan laporan ke Supabase (Materi 05 Validasi + Materi 09 AlertDialog)
        btnSubmitReport.setOnClickListener {

            val location = etLocation.text.toString().trim()
            val description = etDescription.text.toString().trim()
            val selectedCategory = spinnerCategory.selectedItem.toString()

            if (location.isEmpty()) {
                etLocation.error = "Lokasi wajib diisi"
                etLocation.requestFocus()
                return@setOnClickListener
            }

            if (description.isEmpty()) {
                etDescription.error = "Deskripsi wajib diisi"
                etDescription.requestFocus()
                return@setOnClickListener
            }

            AlertDialog.Builder(requireContext())
                .setTitle("Kirim Laporan?")
                .setMessage("Kategori: $selectedCategory\nLokasi: $location\n\nPastikan data laporan sudah benar.")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Ya, Kirim") { _, _ ->
                    kirimLaporan(selectedCategory, location, description)
                }
                .show()
        }
    }

    private fun kirimLaporan(
        selectedCategory: String,
        location: String,
        description: String
    ) {
        btnSubmitReport.isEnabled = false

        viewLifecycleOwner.lifecycleScope.launch {

            try {
                val report = ReportRequest(
                    title = selectedCategory,
                    category = selectedCategory,
                    description = description,
                    location = location,
                    status = "Menunggu"
                )

                val response = RetrofitClient.api.createReport(report)

                if (response.isSuccessful) {

                    Toast.makeText(
                        requireContext(),
                        "Laporan berhasil disimpan",
                        Toast.LENGTH_SHORT
                    ).show()

                    etLocation.text.clear()
                    etDescription.text.clear()

                } else {

                        val errorMessage = response.errorBody()?.string()

                        Log.e(
                            "SUPABASE",
                            "Gagal menyimpan: ${response.code()} - $errorMessage"
                        )

                        Toast.makeText(
                            requireContext(),
                            "Gagal menyimpan laporan: ${response.code()}",
                            Toast.LENGTH_LONG
                        ).show()
                    }

                } catch (e: Exception) {

                    Log.e("SUPABASE", "Error: ${e.message}", e)

                    Toast.makeText(
                        requireContext(),
                        "Terjadi kesalahan: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()

                } finally {
                    btnSubmitReport.isEnabled = true
                }
            }
        }
    }
