package com.example.benito_tia

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.benito_tia.data.AppDatabase
import com.example.benito_tia.databinding.ActivityNotificationBinding
import com.example.benito_tia.databinding.ItemNotificationBinding
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class NotificationItem(
    val key: String,
    val title: String,
    val body: String,
    val time: String,
    val reportId: Int,
    val isRead: Boolean
)

class NotificationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNotificationBinding
    private var items: List<NotificationItem> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNotificationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbarNotification.setNavigationOnClickListener { finish() }
        binding.btnMarkAllRead.setOnClickListener {
            val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            val editor = prefs.edit()
            items.forEach { editor.putBoolean(it.key, true) }
            editor.apply()
            loadNotifications()
        }

        loadNotifications()
    }

    override fun onResume() {
        super.onResume()
        loadNotifications()
    }

    private fun loadNotifications() {
        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        lifecycleScope.launch {
            val reports = AppDatabase.getInstance(this@NotificationActivity)
                .reportDao()
                .getAllReports()

            val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))
            val built = mutableListOf<NotificationItem>()

            reports.forEach { entity ->
                val key = "notif_report_${entity.id}"
                built.add(
                    NotificationItem(
                        key = key,
                        title = "Laporan ${entity.status}: ${entity.title}",
                        body = "Kategori ${entity.category} • Lokasi: ${entity.location.ifBlank { "-" }}",
                        time = dateFormat.format(Date(entity.createdAt)),
                        reportId = entity.id,
                        isRead = prefs.getBoolean(key, false)
                    )
                )
            }

            if (built.isEmpty()) {
                val welcomeKey = "notif_welcome"
                built.add(
                    NotificationItem(
                        key = welcomeKey,
                        title = "Selamat datang di SiComplaint",
                        body = "Buat laporan baru untuk memantau progres penanganan secara real-time.",
                        time = "Info Sistem",
                        reportId = -1,
                        isRead = prefs.getBoolean(welcomeKey, false)
                    )
                )
            }

            items = built
            val unreadCount = items.count { !it.isRead }
            binding.tvNotifSummary.text = "$unreadCount belum dibaca"
            binding.listNotifications.emptyView = binding.tvEmptyNotifications
            binding.listNotifications.adapter = NotificationAdapter(items)
            binding.listNotifications.setOnItemClickListener { _, _, position, _ ->
                val clicked = items[position]
                prefs.edit().putBoolean(clicked.key, true).apply()
                loadNotifications()
                if (clicked.reportId > 0) {
                    DetailActivity.open(this@NotificationActivity, clicked.reportId)
                }
            }
        }
    }

    private class NotificationAdapter(
        private val data: List<NotificationItem>
    ) : BaseAdapter() {

        override fun getCount(): Int = data.size
        override fun getItem(position: Int): NotificationItem = data[position]
        override fun getItemId(position: Int): Long = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val binding: ItemNotificationBinding
            val view: View
            if (convertView == null) {
                binding = ItemNotificationBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
                view = binding.root
                view.tag = binding
            } else {
                view = convertView
                binding = view.tag as ItemNotificationBinding
            }

            val item = data[position]
            binding.tvNotifTitle.text = item.title
            binding.tvNotifBody.text = item.body
            binding.tvNotifTime.text = item.time
            binding.dotUnread.visibility = if (item.isRead) View.INVISIBLE else View.VISIBLE
            val bgColor = if (item.isRead) R.color.white else R.color.mint_green
            view.setBackgroundColor(ContextCompat.getColor(parent.context, bgColor))
            return view
        }
    }

    companion object {
        private const val PREFS_NAME = "NOTIF_PREFS"
    }
}
