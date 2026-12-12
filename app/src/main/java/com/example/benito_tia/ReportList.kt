package com.example.benito_tia

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.benito_tia.data.remote.RetrofitClient
import com.google.android.material.chip.ChipGroup
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.launch

class ReportList : Fragment() {

    private lateinit var reportAdapter: ReportAdapter
    private var allReports: List<Report> = emptyList()

    private var selectedTab = 0
    private var searchQuery = ""
    private var selectedChipStatus: String? = null
    private var tvEmptyReports: TextView? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_report_list,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val rvReports = view.findViewById<RecyclerView>(R.id.rvReports)
        val tabLayout = view.findViewById<TabLayout>(R.id.tabLayoutReports)
        val btnBack = view.findViewById<ImageView>(R.id.btnBackList)
        val etSearch = view.findViewById<EditText>(R.id.etSearchReports)
        val chipGroup = view.findViewById<ChipGroup>(R.id.chipGroupStatus)
        tvEmptyReports = view.findViewById(R.id.tvEmptyReports)

        reportAdapter = ReportAdapter(emptyList()) { report ->
            DetailActivity.open(requireContext(), report.id)
        }

        etSearch.doAfterTextChanged { text ->
            searchQuery = text?.toString()?.trim().orEmpty()
            filterReports()
        }

        chipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            selectedChipStatus = when (checkedIds.firstOrNull()) {
                R.id.chipMenunggu -> "Menunggu"
                R.id.chipDiproses -> "Diproses"
                R.id.chipSelesai -> "Selesai"
                else -> null
            }
            filterReports()
        }

        rvReports.layoutManager = LinearLayoutManager(requireContext())
        rvReports.adapter = reportAdapter

        loadReports()

        tabLayout.addOnTabSelectedListener(
            object : TabLayout.OnTabSelectedListener {
                override fun onTabSelected(tab: TabLayout.Tab) {
                    selectedTab = tab.position
                    filterReports()
                }

                override fun onTabUnselected(tab: TabLayout.Tab) {}
                override fun onTabReselected(tab: TabLayout.Tab) {}
            }
        )

        btnBack.setOnClickListener {
            (requireActivity() as MainActivity).openHome()
        }
    }

    private fun loadReports() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.getReports()
                if (response.isSuccessful) {
                    val responseData = response.body().orEmpty()
                    allReports = responseData.map { item ->
                        Report(
                            title = item.title,
                            category = item.category,
                            date = item.created_at.substringBefore("T"),
                            status = item.status,
                            id = item.id
                        )
                    }
                    filterReports()
                    Log.d("SUPABASE_GET", "Berhasil mengambil ${allReports.size} laporan")
                } else {
                    val errorMessage = response.errorBody()?.string()
                    Log.e("SUPABASE_GET", "HTTP ${response.code()}: $errorMessage")
                    Toast.makeText(
                        requireContext(),
                        "Gagal mengambil laporan: ${response.code()}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Log.e("SUPABASE_GET", "Error mengambil laporan", e)
                Toast.makeText(
                    requireContext(),
                    "Terjadi kesalahan: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun filterReports() {
        val tabFiltered = when (selectedTab) {
            0 -> allReports
            1 -> allReports.filter {
                it.status == "Menunggu" || it.status == "Diproses"
            }
            2 -> allReports.filter {
                it.status == "Selesai"
            }
            else -> allReports
        }

        val filteredReports = tabFiltered.filter { report ->
            val matchChip = selectedChipStatus == null ||
                report.status.equals(selectedChipStatus, ignoreCase = true)
            val matchQuery = searchQuery.isBlank() ||
                report.title.contains(searchQuery, ignoreCase = true) ||
                report.category.contains(searchQuery, ignoreCase = true)
            matchChip && matchQuery
        }

        reportAdapter.updateReports(filteredReports)
        tvEmptyReports?.visibility = if (filteredReports.isEmpty()) View.VISIBLE else View.GONE
    }
}
