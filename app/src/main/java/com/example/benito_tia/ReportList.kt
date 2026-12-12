
package com.example.benito_tia

import android.app.AlertDialog
import android.os.Bundle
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
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.benito_tia.data.AppDatabase
import com.google.android.material.chip.ChipGroup
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReportList : Fragment() {



    private lateinit var reportAdapter: ReportAdapter
    private lateinit var reports: List<Report>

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

        val rvReports =
            view.findViewById<RecyclerView>(R.id.rvReports)

        val tabLayout =
            view.findViewById<TabLayout>(R.id.tabLayoutReports)

        val btnBack =
            view.findViewById<ImageView>(R.id.btnBackList)

        val etSearch =
            view.findViewById<EditText>(R.id.etSearchReports)

        val chipGroup =
            view.findViewById<ChipGroup>(R.id.chipGroupStatus)

        tvEmptyReports =
            view.findViewById(R.id.tvEmptyReports)

        // Inisialisasi RecyclerView
        reports = emptyList()
        reportAdapter = ReportAdapter(reports) { report ->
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

        rvReports.layoutManager =
            LinearLayoutManager(requireContext())

        rvReports.adapter = reportAdapter

        // Filter berdasarkan tab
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

        // Aktifkan swipe to delete
        setupSwipeToDelete(rvReports)

        // Tombol kembali
        btnBack.setOnClickListener {
            (requireActivity() as MainActivity).openHome()
        }

        // Ambil data dari Room
        loadReports()
    }

    // Mengambil data dari database
    private fun loadReports() {

        val database =
            AppDatabase.getInstance(requireContext())

        viewLifecycleOwner.lifecycleScope.launch {

            try {
                val result =
                    database.reportDao().getAllReports()

                val dateFormat = SimpleDateFormat(
                    "dd MMMM yyyy",
                    Locale("id", "ID")
                )

                reports = result.map { entity ->

                    Report(
                        title = entity.title,
                        category = entity.category,
                        date = dateFormat.format(
                            Date(entity.createdAt)
                        ),
                        status = entity.status,
                        id = entity.id
                    )
                }

                filterReports()

            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Gagal mengambil laporan: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // Filter laporan berdasarkan tab, search, dan chip status
    private fun filterReports() {

        val tabFiltered = when (selectedTab) {

            0 -> reports

            1 -> reports.filter {
                it.status == "Menunggu" ||
                        it.status == "Diproses"
            }

            2 -> reports.filter {
                it.status == "Selesai"
            }

            else -> reports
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

    // Mengaktifkan swipe pada kartu laporan
    private fun setupSwipeToDelete(
        recyclerView: RecyclerView
    ) {

        val swipeCallback =
            object : ItemTouchHelper.SimpleCallback(
                0,
                ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
            ) {

                override fun onMove(
                    recyclerView: RecyclerView,
                    viewHolder: RecyclerView.ViewHolder,
                    target: RecyclerView.ViewHolder
                ): Boolean {
                    return false
                }

                override fun onSwiped(
                    viewHolder: RecyclerView.ViewHolder,
                    direction: Int
                ) {

                    val position =
                        viewHolder.bindingAdapterPosition

                    if (position == RecyclerView.NO_POSITION) {
                        return
                    }

                    val report =
                        reportAdapter.getReportAt(position)

                    // Dialog konfirmasi
                    AlertDialog.Builder(requireContext())
                        .setTitle("Hapus Laporan?")
                        .setMessage(
                            "Apakah kamu yakin ingin menghapus laporan \"${report.title}\"?"
                        )
                        .setNegativeButton("Batal") { dialog, _ ->
                            reportAdapter.notifyItemChanged(position)
                            dialog.dismiss()
                        }
                        .setPositiveButton("Hapus") { dialog, _ ->
                            deleteReport(report)
                            dialog.dismiss()
                        }
                        .setOnCancelListener {
                            reportAdapter.notifyItemChanged(position)
                        }
                        .show()
                }
            }

        ItemTouchHelper(swipeCallback)
            .attachToRecyclerView(recyclerView)
    }

    // Menghapus laporan dari Room Database
    private fun deleteReport(report: Report) {

        val database =
            AppDatabase.getInstance(requireContext())

        viewLifecycleOwner.lifecycleScope.launch {

            try {
                database.reportDao()
                    .deleteReportById(report.id)

                // Hapus dari daftar lokal
                reports = reports.filterNot {
                    it.id == report.id
                }

                // Perbarui RecyclerView
                filterReports()

                Toast.makeText(
                    requireContext(),
                    "Laporan berhasil dihapus",
                    Toast.LENGTH_SHORT
                ).show()

            } catch (e: Exception) {
                reportAdapter.notifyDataSetChanged()

                Toast.makeText(
                    requireContext(),
                    "Gagal menghapus laporan: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}