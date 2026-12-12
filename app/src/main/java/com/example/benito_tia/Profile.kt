package com.example.benito_tia

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.benito_tia.data.remote.RetrofitClient
import kotlinx.coroutines.launch

class Profile : Fragment() {

    private var tvProfileName: TextView? = null
    private var tvProfileEmail: TextView? = null
    private var tvTotalReports: TextView? = null
    private var tvCompletedReports: TextView? = null
    private var tvProcessingReports: TextView? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        tvProfileName = view.findViewById(R.id.tvProfileName)
        tvProfileEmail = view.findViewById(R.id.tvProfileEmail)
        tvTotalReports = view.findViewById(R.id.tvTotalReports)
        tvCompletedReports = view.findViewById(R.id.tvCompletedReports)
        tvProcessingReports = view.findViewById(R.id.tvProcessingReports)

        view.findViewById<View>(R.id.btnNotification).setOnClickListener {
            startActivity(Intent(requireContext(), NotificationActivity::class.java))
        }

        view.findViewById<View>(R.id.btnSettings).setOnClickListener {
            WebViewActivity.open(requireContext())
        }

        view.findViewById<View>(R.id.btnEditProfile).setOnClickListener {
            showEditProfileDialog()
        }

        view.findViewById<View>(R.id.btnHistory).setOnClickListener {
            (requireActivity() as MainActivity).openReportList()
        }

        view.findViewById<View>(R.id.btnSaved).setOnClickListener {
            (requireActivity() as MainActivity).openReportList()
        }

        view.findViewById<View>(R.id.btnHelp).setOnClickListener {
            WebViewActivity.open(
                requireContext(),
                "https://www.lapor.go.id/",
                "Bantuan & Portal LAPOR!"
            )
        }

        view.findViewById<View>(R.id.btnAbout).setOnClickListener {
            startActivity(Intent(requireContext(), AboutActivity::class.java))
        }

        view.findViewById<View>(R.id.btnLogout).setOnClickListener {
            (requireActivity() as MainActivity).showLogoutDialog()
        }

        refreshProfileInfo()
        refreshReportStats()
    }

    override fun onResume() {
        super.onResume()
        refreshProfileInfo()
        refreshReportStats()
    }

    private fun refreshProfileInfo() {
        val prefs = requireContext().getSharedPreferences("SiComplaintPrefs", Context.MODE_PRIVATE)
        val savedName = prefs.getString("userName", "Benito Noel")?.takeIf { it.isNotBlank() } ?: "Benito Noel"
        val savedEmail = prefs.getString("userEmail", "benito@gmail.com")?.takeIf { it.isNotBlank() } ?: "benito@gmail.com"
        tvProfileName?.text = savedName
        tvProfileEmail?.text = savedEmail
    }

    private fun refreshReportStats() {
        viewLifecycleOwner.lifecycleScope.launch {
            val allReports = try {
                val response = RetrofitClient.api.getReports()
                if (response.isSuccessful) response.body().orEmpty() else emptyList()
            } catch (_: Exception) {
                emptyList()
            }

            val total = allReports.size
            val completed = allReports.count { it.status.equals("Selesai", ignoreCase = true) }
            val processing = allReports.count {
                it.status.equals("Diproses", ignoreCase = true) ||
                    it.status.equals("Menunggu", ignoreCase = true)
            }

            tvTotalReports?.text = total.toString()
            tvCompletedReports?.text = completed.toString()
            tvProcessingReports?.text = processing.toString()
        }
    }

    private fun showEditProfileDialog() {
        val prefs = requireContext().getSharedPreferences("SiComplaintPrefs", Context.MODE_PRIVATE)
        val currentName = prefs.getString("userName", "Benito Noel") ?: "Benito Noel"

        val container = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            val pad = (20 * resources.displayMetrics.density).toInt()
            setPadding(pad, pad, pad, pad / 2)
        }

        val etName = EditText(requireContext()).apply {
            hint = "Masukkan nama lengkap"
            setText(currentName)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
        }
        container.addView(etName)

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Edit Nama Pengguna")
            .setView(container)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val newName = etName.text.toString().trim()
                if (newName.isEmpty()) {
                    etName.error = "Nama wajib diisi"
                } else {
                    prefs.edit().putString("userName", newName).apply()
                    refreshProfileInfo()
                    Toast.makeText(requireContext(), "Nama diperbarui", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                }
            }
        }
        dialog.show()
    }
}
