package com.example.justhydrate.ui

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.justhydrate.data.AppDatabase
import com.example.justhydrate.databinding.FragmentCalendarBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

class CalendarFragment : Fragment() {

    private var _binding: FragmentCalendarBinding? = null
    private val binding get() = _binding!!
    private var currentYearMonth = YearMonth.now()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCalendarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupMonthNavigation()
        loadCurrentMonth()

        val viewModel = ViewModelProvider(requireActivity())[MainViewModel::class.java]
        viewModel.todayRecords.observe(viewLifecycleOwner) {
            loadMonth(currentYearMonth)
        }
    }

    private fun setupMonthNavigation() {
        binding.buttonPreviousMonth.setOnClickListener {
            currentYearMonth = currentYearMonth.minusMonths(1)
            loadMonth(currentYearMonth)
            updateMonthTitle(currentYearMonth)
        }

        binding.buttonNextMonth.setOnClickListener {
            currentYearMonth = currentYearMonth.plusMonths(1)
            loadMonth(currentYearMonth)
            updateMonthTitle(currentYearMonth)
        }

        updateMonthTitle(currentYearMonth)
    }

    private fun loadCurrentMonth() {
        loadMonth(YearMonth.now())
    }

    private fun loadMonth(yearMonth: YearMonth) {
        currentYearMonth = yearMonth

        CoroutineScope(Dispatchers.Main).launch {
            val db = AppDatabase.getDatabase(requireContext())
            val profile = withContext(Dispatchers.IO) { db.userProfileDao().getUserProfileSync() }
            val dailyGoal = profile?.dailyGoalMl ?: 2000

            val today = LocalDate.now()
            val daysInMonth = yearMonth.lengthOfMonth()
            val firstDayOfWeek = yearMonth.atDay(1).dayOfWeek.value % 7

            val monthData = mutableMapOf<String, Boolean>()
            withContext(Dispatchers.IO) {
                for (day in 1..daysInMonth) {
                    val date = yearMonth.atDay(day).format(DateTimeFormatter.ISO_LOCAL_DATE)
                    val total = db.waterRecordDao().getTotalWaterForDate(date)
                    monthData[date] = (total ?: 0) >= dailyGoal
                }
            }

            binding.calendarContainer.removeAllViews()

            val cellHeight = 72

            val headerRow = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }

            val dayNames = arrayOf("Вс", "Пн", "Вт", "Ср", "Чт", "Пт", "Сб")
            for (dayName in dayNames) {
                val tv = TextView(requireContext()).apply {
                    text = dayName
                    textSize = 14f
                    gravity = Gravity.CENTER
                    setTextColor(Color.GRAY)
                    setPadding(0, 12, 0, 12)
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                }
                headerRow.addView(tv)
            }
            binding.calendarContainer.addView(headerRow)

            var dayCounter = 1
            val totalWeeks = (firstDayOfWeek + daysInMonth + 6) / 7

            for (week in 0 until totalWeeks) {
                val weekRow = LinearLayout(requireContext()).apply {
                    orientation = LinearLayout.HORIZONTAL
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        cellHeight
                    )
                }

                for (dayOfWeek in 0..6) {
                    if ((week == 0 && dayOfWeek < firstDayOfWeek) || dayCounter > daysInMonth) {
                        val emptyView = View(requireContext()).apply {
                            layoutParams = LinearLayout.LayoutParams(0, cellHeight, 1f)
                        }
                        weekRow.addView(emptyView)
                    } else {
                        val date = yearMonth.atDay(dayCounter)
                        val dateStr = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
                        val isCompleted = monthData[dateStr] ?: false
                        val isToday = date == today

                        val bgColor = when {
                            isCompleted -> Color.parseColor("#4CAF50")
                            isToday -> Color.parseColor("#E3F2FD")
                            else -> Color.TRANSPARENT
                        }
                        val textColor = if (isCompleted) Color.WHITE else Color.BLACK

                        val dayView = TextView(requireContext()).apply {
                            text = dayCounter.toString()
                            textSize = 18f
                            gravity = Gravity.CENTER
                            setTextColor(textColor)
                            setBackgroundColor(bgColor)
                            setPadding(0, 8, 0, 8)
                            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
                            setOnClickListener {
                                showDayStats(dateStr)
                            }
                        }
                        weekRow.addView(dayView)
                        dayCounter++
                    }
                }
                binding.calendarContainer.addView(weekRow)
            }
        }
    }

    private fun updateMonthTitle(yearMonth: YearMonth) {
        val monthNames = arrayOf(
            "Январь", "Февраль", "Март", "Апрель", "Май", "Июнь",
            "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"
        )
        binding.textViewMonthTitle.text = "${monthNames[yearMonth.monthValue - 1]} ${yearMonth.year}"
    }

    private fun showDayStats(date: String) {
        CoroutineScope(Dispatchers.Main).launch {
            val db = AppDatabase.getDatabase(requireContext())
            val total = withContext(Dispatchers.IO) { db.waterRecordDao().getTotalWaterForDate(date) }
            val profile = withContext(Dispatchers.IO) { db.userProfileDao().getUserProfileSync() }
            val goal = profile?.dailyGoalMl ?: 2000
            Toast.makeText(context, "Выпито: $total мл из $goal мл", Toast.LENGTH_LONG).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}