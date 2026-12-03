package com.example.ujianscan

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog

class HistoryActivity : BaseActivity() {

    private val items = mutableListOf<HistoryEntry>()
    private lateinit var adapter: ArrayAdapter<HistoryEntry>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        adapter = object : ArrayAdapter<HistoryEntry>(
            this, android.R.layout.simple_list_item_2, android.R.id.text1, items
        ) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val v = super.getView(position, convertView, parent)
                val e = getItem(position)!!
                v.findViewById<TextView>(android.R.id.text1).text = e.url
                v.findViewById<TextView>(android.R.id.text2).text = describe(e)
                return v
            }
        }

        val lv = findViewById<ListView>(R.id.lvHistory)
        lv.adapter = adapter
        lv.emptyView = findViewById(R.id.tvEmpty)
        lv.setOnItemClickListener { _, _, pos, _ ->
            ExamLauncher.open(this, items[pos].url, "Riwayat")
        }

        findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<Button>(R.id.btnClear).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Hapus semua riwayat?")
                .setMessage("Seluruh riwayat scan dan akses link akan dihapus.")
                .setPositiveButton("Hapus") { _, _ ->
                    HistoryStore.clear(this)
                    reload()
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }

    override fun onResume() {
        super.onResume()
        reload()
    }

    private fun reload() {
        items.clear()
        items.addAll(HistoryStore.all(this))
        adapter.notifyDataSetChanged()
    }

    private fun describe(e: HistoryEntry): String {
        val start = TimeUtil.format("d MMM yyyy HH:mm", e.start)
        val label = TimeUtil.label()
        if (e.end <= e.start) return "${e.source} • $start $label"
        val end = TimeUtil.format("HH:mm", e.end)
        val mins = (e.end - e.start) / 60000
        val dur = if (mins < 1) "<1 mnt" else "$mins mnt"
        return "${e.source} • $start – $end $label ($dur)"
    }
}
