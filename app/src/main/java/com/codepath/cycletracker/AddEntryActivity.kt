package com.codepath.cycletracker

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.codepath.cycletracker.databinding.ActivityAddEntryBinding
import kotlinx.coroutines.launch
import java.util.Calendar

private const val STATE_DATE = "STATE_DATE"

class AddEntryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEntryBinding
    private var selectedDateMillis = Dates.startOfDay(System.currentTimeMillis())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEntryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        title = getString(R.string.add_entry_title)

        savedInstanceState?.let { selectedDateMillis = it.getLong(STATE_DATE, selectedDateMillis) }

        updateDateButton()
        updatePainText(binding.painSlider.value.toInt())

        binding.dateButton.setOnClickListener { showDatePicker() }
        binding.painSlider.addOnChangeListener { _, value, _ -> updatePainText(value.toInt()) }
        binding.saveButton.setOnClickListener { saveEntry() }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putLong(STATE_DATE, selectedDateMillis)
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun showDatePicker() {
        val cal = Calendar.getInstance().apply { timeInMillis = selectedDateMillis }
        DatePickerDialog(
            this,
            { _, year, month, day ->
                val picked = Calendar.getInstance().apply { set(year, month, day) }
                selectedDateMillis = Dates.startOfDay(picked.timeInMillis)
                updateDateButton()
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).apply {
            datePicker.maxDate = System.currentTimeMillis()
        }.show()
    }

    private fun updateDateButton() {
        binding.dateButton.text = Dates.format(selectedDateMillis)
    }

    private fun updatePainText(level: Int) {
        binding.painLabel.text = getString(R.string.pain_label_format, level)
    }

    private fun selectedFlow(): FlowLevel = when (binding.flowChipGroup.checkedChipId) {
        R.id.chipSpotting -> FlowLevel.SPOTTING
        R.id.chipLight -> FlowLevel.LIGHT
        R.id.chipMedium -> FlowLevel.MEDIUM
        R.id.chipHeavy -> FlowLevel.HEAVY
        else -> FlowLevel.NONE
    }

    private fun saveEntry() {
        val entry = CycleEntry(
            dateMillis = selectedDateMillis,
            flow = selectedFlow().name,
            painLevel = binding.painSlider.value.toInt(),
            isPeriodStart = binding.periodStartCheckBox.isChecked,
            notes = binding.notesInput.text?.toString()?.trim().orEmpty()
        )

        binding.saveButton.isEnabled = false
        lifecycleScope.launch {
            (application as CycleApplication).db.cycleEntryDao().insert(entry)
            Toast.makeText(this@AddEntryActivity, R.string.entry_saved, Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
