package com.example.studyhub

import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.studyhub.data.local.DatabaseProvider
import com.example.studyhub.data.local.entity.CalendarEventEntity
import com.example.studyhub.data.remote.api.RetrofitClient
import com.example.studyhub.data.remote.weather.ForecastItem
import com.example.studyhub.data.remote.weather.WeatherClient
import com.example.studyhub.data.repository.CalendarEventRepository
import com.example.studyhub.data.repository.UserRepository
import com.example.studyhub.util.eventStatusLabel
import com.example.studyhub.util.eventTypeLabel
import com.google.android.material.card.MaterialCardView
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Calendar
import java.util.Date
import java.util.Locale

class HomeScreen : Fragment(R.layout.activity_home_screen) {

    private val TAG = "HomeScreen"
    private var forecastDays: List<ForecastItem> = emptyList()
    private lateinit var eventRepository: CalendarEventRepository
    private lateinit var userRepository: UserRepository

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val db = DatabaseProvider.getDatabase(requireContext())
        val api = RetrofitClient.apiService
        eventRepository = CalendarEventRepository(db.calendarEventDao(), api)
        userRepository = UserRepository(db.userDao(), api)

        // Nav cards
        view.findViewById<MaterialCardView>(R.id.cardStudySpots).setOnClickListener {
            findNavController().navigate(R.id.action_home_to_study_spots)
        }
        view.findViewById<MaterialCardView>(R.id.cardMyNotes).setOnClickListener {
            findNavController().navigate(R.id.action_home_to_my_notes)
        }

        loadUserName(view)
        loadTimeline(view)
        loadWeather(view)
    }

    private fun loadUserName(view: View) {
        val tvUserName = view.findViewById<TextView>(R.id.tvUserName)
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: run {
            tvUserName.text = getString(R.string.guest)
            return
        }
        viewLifecycleOwner.lifecycleScope.launch {
            val user = userRepository.observeUser(userId).first()
            tvUserName.text = user?.fullName?.takeIf { it.isNotBlank() }
                ?: getString(R.string.welcome_to_studyhub)
        }
    }

    private fun loadTimeline(view: View) {
        val container = view.findViewById<LinearLayout>(R.id.timelineContainer)
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return

        viewLifecycleOwner.lifecycleScope.launch {
            // Refresh from API (silently fails offline)
            try { eventRepository.refreshEvents(userId) } catch (_: Exception) {}

            val events = eventRepository.observeEvents(userId).first()

            // Filter to today only
            val today = LocalDate.now(ZoneId.systemDefault())
            val todayEvents = events.filter { event ->
                parseIsoDate(event.date) == today
            }.sortedBy { parseIsoDate(it.date) }

            container.removeAllViews()

            if (todayEvents.isEmpty()) {
                val tv = TextView(requireContext()).apply {
                    text = getString(R.string.nothing_scheduled_today)
                    setTextColor(0xFF888888.toInt())
                    textSize = 13f
                    setPadding(0, 8, 0, 8)
                }
                container.addView(tv)
                return@launch
            }

            todayEvents.forEach { event ->
                val itemView = LayoutInflater.from(requireContext())
                    .inflate(R.layout.item_timeline_event, container, false)

                val dot = itemView.findViewById<View>(R.id.dotIndicator)
                val tvTime = itemView.findViewById<TextView>(R.id.tvEventTime)
                val tvTitle = itemView.findViewById<TextView>(R.id.tvEventTitle)
                val tvStatus = itemView.findViewById<TextView>(R.id.tvEventStatus)

                // Dot color by event type
                val dotColor = when (event.type) {
                    "Assignment" -> 0xFFE53935.toInt()
                    "Exam" -> 0xFFFF9800.toInt()
                    "Class" -> 0xFF2196F3.toInt()
                    else -> 0xFF673AB7.toInt()
                }
                (dot.background as? GradientDrawable)?.setColor(dotColor)

                tvTime.text = formatEventTime(event.date)
                tvTitle.text = event.title
                tvStatus.text = event.status?.let { eventStatusLabel(requireContext(), it) } ?: "—"

                // Chip background by status
                val chipColor = when (event.status) {
                    "Completed" -> 0xFF4CAF50.toInt()
                    "Submitted" -> 0xFF4CAF50.toInt()
                    "Missed" -> 0xFFE53935.toInt()
                    else -> 0xFF673AB7.toInt()
                }
                (tvStatus.background as? GradientDrawable)?.setColor(chipColor)

                container.addView(itemView)
            }
        }
    }

    private fun parseIsoDate(iso: String?): LocalDate? = try {
        iso?.let { Instant.parse(it).atZone(ZoneId.systemDefault()).toLocalDate() }
    } catch (e: Exception) { null }

    private fun formatEventTime(iso: String?): String {
        return try {
            val instant = Instant.parse(iso)
            val date = Date.from(instant)
            SimpleDateFormat("HH:mm", Locale.getDefault()).format(date)
        } catch (e: Exception) {
            "—"
        }
    }

    private fun loadWeather(view: View) {
        val tvCity = view.findViewById<TextView>(R.id.tvCity)
        val tvTemp = view.findViewById<TextView>(R.id.tvTemperature)
        val tvDesc = view.findViewById<TextView>(R.id.tvWeatherDescription)
        val tvHumidity = view.findViewById<TextView>(R.id.tvHumidity)
        val tvWind = view.findViewById<TextView>(R.id.tvWind)
        val spinner = view.findViewById<Spinner>(R.id.spinnerDay)

        tvCity.text = WeatherClient.DEFAULT_CITY
        tvTemp.text = "--°C"
        tvDesc.text = getString(R.string.loading_forecast)

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val current = WeatherClient.api.getCurrentWeather(
                    city = WeatherClient.DEFAULT_CITY,
                    apiKey = WeatherClient.API_KEY,
                    lang = resources.configuration.locales[0].language
                )

                val currentTemp = current.main.temp.toInt()
                val currentDesc = current.weather.firstOrNull()?.description
                    ?.replaceFirstChar { it.uppercase() } ?: "—"

                val forecast = WeatherClient.api.getForecast(
                    city = WeatherClient.DEFAULT_CITY,
                    apiKey = WeatherClient.API_KEY,
                    count = 24,
                    lang = resources.configuration.locales[0].language
                )

                forecastDays = forecast.list
                    .filterIndexed { index, _ -> index % 8 == 0 }
                    .take(3)

                val labels = forecastDays.mapIndexed { index, item ->
                    when (index) {
                        0 -> getString(R.string.forecast_today, formatDay(item.dtTxt))
                        1 -> getString(R.string.forecast_tomorrow, formatDay(item.dtTxt))
                        else -> formatDay(item.dtTxt)
                    }
                }

                spinner.adapter = ArrayAdapter(
                    requireContext(),
                    android.R.layout.simple_spinner_item,
                    labels
                ).apply { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

                tvTemp.text = "$currentTemp°C"
                tvDesc.text = currentDesc
                tvHumidity.text = getString(R.string.humidity_value, current.main.humidity.toString())
                tvWind.text = getString(R.string.wind_value, current.wind.speed.toString())

                spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                        val day = forecastDays.getOrNull(pos) ?: return
                        tvTemp.text = "${day.main.temp.toInt()}°C"
                        tvDesc.text = day.weather.firstOrNull()?.description
                            ?.replaceFirstChar { it.uppercase() } ?: "—"
                        tvHumidity.text = getString(R.string.humidity_value, day.main.humidity.toString())
                        tvWind.text = getString(R.string.wind_value, day.wind.speed.toString())
                    }
                    override fun onNothingSelected(p: AdapterView<*>?) {}
                }
            } catch (e: Exception) {
                Log.e(TAG, "Weather failed: ${e.message}", e)
                tvDesc.text = getString(R.string.weather_unavailable)
            }
        }
    }

    private fun formatDay(dtTxt: String): String = try {
        val parser = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val date = parser.parse(dtTxt) ?: return dtTxt
        SimpleDateFormat("EEE dd", Locale.getDefault()).format(date)
    } catch (e: Exception) { dtTxt }
}