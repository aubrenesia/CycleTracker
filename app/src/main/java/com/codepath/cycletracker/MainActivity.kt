package com.codepath.cycletracker

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.codepath.cycletracker.databinding.ActivityMainBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val adapter = CycleEntryAdapter { entry -> confirmDelete(entry) }
    private val dao by lazy { (application as CycleApplication).db.cycleEntryDao() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.entriesRecyclerView.adapter = adapter
        binding.entriesRecyclerView.layoutManager = LinearLayoutManager(this).also {
            binding.entriesRecyclerView.addItemDecoration(DividerItemDecoration(this, it.orientation))
        }

        binding.addEntryFab.setOnClickListener {
            startActivity(Intent(this, AddEntryActivity::class.java))
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                dao.getAll().collect { entries ->
                    adapter.submitList(entries)
                    binding.emptyView.isVisible = entries.isEmpty()
                    showSummary(entries)
                }
            }
        }
    }

    private fun showSummary(entries: List<CycleEntry>) {
        val summary = CycleStats.summarize(entries, Dates.startOfDay(System.currentTimeMillis()))
        val start = summary.lastPeriodStartMillis

        binding.summaryText.text = if (start == null) {
            getString(R.string.summary_empty)
        } else {
            val lines = mutableListOf(
                getString(R.string.summary_last_period, Dates.format(start), summary.cycleDay)
            )
            summary.averageCycleLength?.let {
                lines += resources.getQuantityString(
                    R.plurals.summary_average, summary.cycleCount, it, summary.cycleCount
                )
            }
            lines.joinToString("\n")
        }
    }

    private fun confirmDelete(entry: CycleEntry) {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.delete_title)
            .setMessage(getString(R.string.delete_message, Dates.format(entry.dateMillis)))
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(R.string.delete) { _, _ ->
                lifecycleScope.launch { dao.delete(entry) }
            }
            .show()
    }
}
