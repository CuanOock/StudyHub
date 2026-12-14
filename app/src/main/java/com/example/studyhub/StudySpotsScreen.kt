package com.example.studyhub

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import android.annotation.SuppressLint
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.studyhub.data.local.DatabaseProvider
import com.example.studyhub.data.local.entity.StudySpotEntity
import com.example.studyhub.data.remote.api.RetrofitClient
import com.example.studyhub.data.repository.StudySpotRepository
import com.example.studyhub.databinding.ActivityStudySpotsScreenBinding
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.UUID

class StudySpotsScreen : Fragment(R.layout.activity_study_spots_screen), OnMapReadyCallback {

    private var _binding: ActivityStudySpotsScreenBinding? = null
    private val binding get() = _binding!!

    private lateinit var map: GoogleMap
    private lateinit var spotRepository: StudySpotRepository
    private val TAG = "StudySpotsScreen"

    // Track currently tapped location for saving
    private var pendingLatLng: LatLng? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = ActivityStudySpotsScreenBinding.bind(view)

        val db = DatabaseProvider.getDatabase(requireContext())
        spotRepository = StudySpotRepository(db.studySpotDao(), RetrofitClient.apiService)

        binding.btnBack.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        // Handle search
        binding.etSearch.setOnEditorActionListener { _, _, _ ->
            val query = binding.etSearch.text.toString().trim()
            if (query.isNotEmpty()) {
                searchSpots(query)
            }
            true
        }

        // Handle "Save to Favourites" button click inside the info card
        binding.btnFavourite.setOnClickListener {
            saveSpotToDatabase()
        }

        // Initialize the Map
        val mapFragment = childFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    @SuppressLint("MissingPermission")
    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap
        Log.d(TAG, "Map is ready")

        // 1. Set default location (e.g., Johannesburg)
        val defaultLocation = LatLng(-26.2041, 28.0473)
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 12f))

        // 2. Enable user location safely
        if (ActivityCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            // Only call this if permission is definitely granted
            map.isMyLocationEnabled = true
        } else {
            // Request permission (the map will automatically update once granted)
            ActivityCompat.requestPermissions(
                requireActivity(),
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
                101
            )
        }

        // 3. Handle marker clicks (show the info card)
        map.setOnMarkerClickListener { marker ->
            binding.cardSpotInfo.visibility = View.VISIBLE
            binding.tvSpotName.text = marker.title
            binding.tvSpotAddress.text = marker.snippet
            pendingLatLng = marker.position
            binding.btnFavourite.text = "Save to Favourites"
            true
        }

        // 4. Handle map clicks (for adding new spots)
        map.setOnMapClickListener { latLng ->
            pendingLatLng = latLng

            binding.cardSpotInfo.visibility = View.VISIBLE
            binding.tvSpotName.text = "New Study Spot"
            binding.tvSpotAddress.text = String.format("%.6f, %.6f", latLng.latitude, latLng.longitude)
            binding.btnFavourite.text = "Save Spot"

            map.clear()
            redrawSavedMarkers()
            map.addMarker(
                MarkerOptions()
                    .position(latLng)
                    .title("Selected Location")
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE))
            )
        }

        fetchSpotsFromApi()
    }

    private fun fetchSpotsFromApi() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                // Try to sync with backend (fail silently if offline)
                spotRepository.refreshSpots()

                // Always observe the local DB
                spotRepository.observeSpots().collect { spots ->
                    map.clear()
                    spots.forEach { spot ->
                        val lat = spot.latitude ?: return@forEach
                        val lng = spot.longitude ?: return@forEach

                        map.addMarker(
                            MarkerOptions()
                                .position(LatLng(lat, lng))
                                .title(spot.name)
                                .snippet(spot.address ?: "No address")
                                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_VIOLET))
                        )
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error loading spots", e)
            }
        }
    }

    private fun redrawSavedMarkers() {
        viewLifecycleOwner.lifecycleScope.launch {
            // Use first() instead of collect() to just get the current list once
            val spots = spotRepository.observeSpots().first()
            spots.forEach { spot ->
                val lat = spot.latitude ?: return@forEach
                val lng = spot.longitude ?: return@forEach
                map.addMarker(
                    MarkerOptions()
                        .position(LatLng(lat, lng))
                        .title(spot.name)
                        .snippet(spot.address ?: "No address")
                        .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_VIOLET))
                )
            }
        }
    }

    private fun saveSpotToDatabase() {
        val latLng = pendingLatLng
        if (latLng == null) {
            Toast.makeText(requireContext(), "Tap the map to select a location first", Toast.LENGTH_SHORT).show()
            return
        }

        // If the button is set to "Save Spot", prompt for a name
        if (binding.btnFavourite.text == "Save Spot") {
            val nameInput = EditText(requireContext()).apply {
                hint = "e.g., Library 3rd Floor"
                setPadding(48, 48, 48, 48)
            }

            AlertDialog.Builder(requireContext())
                .setTitle("Name this study spot")
                .setView(nameInput)
                .setPositiveButton("Save") { _, _ ->
                    val name = nameInput.text.toString().trim()
                    if (name.isEmpty()) {
                        Toast.makeText(requireContext(), "Name cannot be empty", Toast.LENGTH_SHORT).show()
                        return@setPositiveButton
                    }
                    insertSpot(name, latLng)
                }
                .setNegativeButton("Cancel", null)
                .show()
        } else {
            // If it's an existing marker, just show a toast (or you can implement favourite toggling)
            Toast.makeText(requireContext(), "Added to favourites!", Toast.LENGTH_SHORT).show()
            // TODO: Update the specific spot in DB to set isFavourite = true if you want this functionality
        }
    }

    private fun insertSpot(name: String, latLng: LatLng) {
        val newSpot = StudySpotEntity(
            studySpotId = UUID.randomUUID().toString(),
            name = name,
            address = String.format("%.6f, %.6f", latLng.latitude, latLng.longitude),
            latitude = latLng.latitude,
            longitude = latLng.longitude,
            isFavourite = false,
            lastUpdated = System.currentTimeMillis()
        )

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                spotRepository.insertSpotLocally(newSpot)
                Toast.makeText(requireContext(), "$name saved!", Toast.LENGTH_SHORT).show()

                // Reset UI
                binding.cardSpotInfo.visibility = View.GONE
                binding.etSearch.setText("")
                pendingLatLng = null

                // The Flow in fetchSpotsFromApi will automatically update the map
            } catch (e: Exception) {
                Log.e(TAG, "Error saving spot", e)
                Toast.makeText(requireContext(), "Failed to save spot", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun searchSpots(query: String) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                // We use a one-time read (first()) instead of collect() so it doesn't keep listening
                val allSpots = spotRepository.observeSpots().first()

                // Filter the list locally
                val filteredSpots = allSpots.filter {
                    it.name.contains(query, ignoreCase = true) ||
                            (it.address?.contains(query, ignoreCase = true) == true)
                }

                if (filteredSpots.isEmpty()) {
                    Toast.makeText(requireContext(), "No spots found", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                // Extract just the names for the dialog list
                val spotNames = filteredSpots.map { it.name }.toTypedArray()

                // Show the popup dialog
                AlertDialog.Builder(requireContext())
                    .setTitle("Search Results")
                    .setItems(spotNames) { _, index ->
                        // When a user clicks an item, get the specific spot and go to it
                        val selectedSpot = filteredSpots[index]
                        navigateToSpot(selectedSpot)
                    }
                    .setNegativeButton("Cancel", null)
                    .show()

            } catch (e: Exception) {
                Log.e(TAG, "Search error", e)
            }
        }
    }

    private fun navigateToSpot(spot: StudySpotEntity) {
        val lat = spot.latitude ?: return
        val lng = spot.longitude ?: return
        val position = LatLng(lat, lng)

        // 1. Move the camera to the spot
        map.animateCamera(CameraUpdateFactory.newLatLngZoom(position, 16f))

        // 2. Clear the map and redraw all saved spots so context isn't lost
        map.clear()
        redrawSavedMarkers()

        // 3. Find and show the info card for the selected spot
        binding.cardSpotInfo.visibility = View.VISIBLE
        binding.tvSpotName.text = spot.name
        binding.tvSpotAddress.text = spot.address ?: "No address"
        binding.btnFavourite.text = "Save to Favourites"

        // Keep track of it in case they want to do something with it
        pendingLatLng = position
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}