package com.example.studyhub.ui.schedule

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.studyhub.R
import com.example.studyhub.data.local.DatabaseProvider
import com.example.studyhub.data.local.entity.CalendarEventEntity
import com.example.studyhub.data.remote.api.RetrofitClient
import com.example.studyhub.data.repository.CalendarEventRepository
import com.example.studyhub.databinding.ActivityScheduleScreenBinding
import com.example.studyhub.ui.schedule.ScheduleAdapter
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

class ScheduleScreen : Fragment(R.layout.activity_schedule_screen) {

    private val TAG = "ScheduleScreen"
    private var _binding: ActivityScheduleScreenBinding? = null
    private val binding get() = _binding!!

    private lateinit var eventRepository: CalendarEventRepository
    private lateinit var adapter: ScheduleAdapter

    private var allEvents: List<CalendarEventEntity> = emptyList()
    private var selectedDate: LocalDate = LocalDate.now()
    private var weekOffset: Int = 0

    private val dayLabels: Array<String> get() = resources.getStringArray(R.array.day_labels_short)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = ActivityScheduleScreenBinding.bind(view)

        val db = DatabaseProvider.getDatabase(requireContext())
        eventRepository = CalendarEventRepository(db.calendarEventDao(), RetrofitClient.apiService)

        adapter = ScheduleAdapter(onEventClick = { event ->
            Log.d(TAG, "Clicked event: ${event.title}")
            // TODO: navigate to event detail
        })

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: run {
            Log.w(TAG, "No signed-in user")
            return
        }

        // Refresh from API (silently fails offline)
        viewLifecycleOwner.lifecycleScope.launch {
            try { eventRepository.refreshEvents(userId) } catch (_: Exception) {}
        }

        // Week navigation
        binding.btnPrevWeek.setOnClickListener {
            weekOffset--
            renderDaySelector()
            renderSelectedDay()
        }

        binding.btnNextWeek.setOnClickListener {
            weekOffset++
            renderDaySelector()
            renderSelectedDay()
        }

        binding.tvTodayShortcut.setOnClickListener {
            weekOffset = 0
            selectedDate = LocalDate.now()
            renderDaySelector()
            renderSelectedDay()
        }

        observeEvents(userId)
    }

    private fun observeEvents(userId: String) {
        viewLifecycleOwner.lifecycleScope.launch {
            eventRepository.observeEvents(userId).collectLatest { events ->
                allEvents = events
                renderDaySelector()
                renderSelectedDay()
            }
        }
    }

    private fun renderDaySelector() {
        val container = binding.daySelectorContainer
        container.removeAllViews()

        val today = LocalDate.now()
        val startOfWeek = today
            .minusDays((today.dayOfWeek.value - 1).toLong())   // Monday
            .plusWeeks(weekOffset.toLong())
        val endOfWeek = startOfWeek.plusDays(6)

        // Header — month/year + week range text
        val monthFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())
        binding.tvMonthYear.text = startOfWeek.format(monthFormatter)

        val rangeFormatter = DateTimeFormatter.ofPattern("dd MMM", Locale.getDefault())
        binding.tvWeekRange.text = when (weekOffset) {
            0 -> getString(R.string.this_week_range, startOfWeek.format(rangeFormatter), endOfWeek.format(rangeFormatter))
            1 -> getString(R.string.next_week_range, startOfWeek.format(rangeFormatter), endOfWeek.format(rangeFormatter))
            -1 -> getString(R.string.last_week_range, startOfWeek.format(rangeFormatter), endOfWeek.format(rangeFormatter))
            else -> "${startOfWeek.format(rangeFormatter)} – ${endOfWeek.format(rangeFormatter)}"
        }

        // Render the 7 day chips
        for (i in 0 until 7) {
            val day = startOfWeek.plusDays(i.toLong())
            val dayView = LayoutInflater.from(requireContext())
                .inflate(R.layout.item_day_chip, container, false)

            val tvDayLabel = dayView.findViewById<TextView>(R.id.tvDayLabel)
            val tvDayNumber = dayView.findViewById<TextView>(R.id.tvDayNumber)
            val dotIndicator = dayView.findViewById<View>(R.id.dotIndicator)

            tvDayLabel.text = dayLabels[day.dayOfWeek.value % 7]
            tvDayNumber.text = day.dayOfMonth.toString()

            // Highlight selected day
            if (day == selectedDate) {
                dayView.setBackgroundResource(R.drawable.bg_day_chip_selected)
                tvDayNumber.setTextColor(0xFF673AB7.toInt())
            } else {
                dayView.setBackgroundResource(R.drawable.bg_day_chip)
                tvDayNumber.setTextColor(0xFF000000.toInt())
            }

            // Highlight today's date if it's in this week but not selected
            if (day == today && day != selectedDate) {
                tvDayLabel.setTextColor(0xFF673AB7.toInt())
            } else {
                tvDayLabel.setTextColor(0xFF888888.toInt())
            }

            // Dot if there are events on this day
            val hasEvents = allEvents.any { event -> parseDate(event.date) == day }
            dotIndicator.visibility = if (hasEvents) View.VISIBLE else View.INVISIBLE

            dayView.setOnClickListener {
                selectedDate = day
                renderDaySelector()
                renderSelectedDay()
            }

            container.addView(dayView)
        }

        // Update event count for the visible week
        val weekEvents = allEvents.filter { event ->
            val d = parseDate(event.date)
            d != null && d >= startOfWeek && d <= endOfWeek
        }
        binding.tvEventCount.text = resources.getQuantityString(R.plurals.events_this_week, weekEvents.size, weekEvents.size)
    }

    private fun renderSelectedDay() {
        val dayEvents = allEvents
            .filter { parseDate(it.date) == selectedDate }
            .sortedBy { it.date }

        adapter.submitList(dayEvents)

        binding.emptyState.visibility = if (dayEvents.isEmpty()) View.VISIBLE else View.GONE
        binding.recyclerView.visibility = if (dayEvents.isEmpty()) View.GONE else View.VISIBLE
    }

    private fun parseDate(iso: String?): LocalDate? = try {
        iso?.let { java.time.Instant.parse(it).atZone(ZoneId.systemDefault()).toLocalDate() }
    } catch (e: Exception) { null }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}