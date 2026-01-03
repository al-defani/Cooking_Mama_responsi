package com.ghifarie.cookingmama

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.net.Uri
import android.os.Bundle
import android.view.*
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.ghifarie.cookingmama.databinding.FragmentMarketBinding
import com.google.android.gms.location.*
import com.google.android.gms.maps.*
import com.google.android.gms.maps.model.*
import com.google.android.material.bottomsheet.BottomSheetBehavior
import java.util.*

class MarketFragment : Fragment(), OnMapReadyCallback {

    private var _binding: FragmentMarketBinding? = null
    private val binding get() = _binding!!
    private lateinit var mMap: GoogleMap
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var bottomSheetBehavior: BottomSheetBehavior<View>
    private lateinit var marketAdapter: MarketAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMarketBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())
        bottomSheetBehavior = BottomSheetBehavior.from(binding.bottomSheet)

        // Setup List di bawah peta
        marketAdapter = MarketAdapter(emptyList()) { addr ->
            // Buka Google Maps asli untuk navigasi
            val gmmIntentUri = Uri.parse("google.navigation:q=${addr.latitude},${addr.longitude}")
            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri).apply { setPackage("com.google.android.apps.maps") }
            startActivity(mapIntent)
        }
        binding.rvMarketList.layoutManager = LinearLayoutManager(context)
        binding.rvMarketList.adapter = marketAdapter

        val mapFragment = childFragmentManager.findFragmentById(R.id.google_map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        // Klik Chips & Search
        binding.chipPasar.setOnClickListener { performSearch("Pasar") }
        binding.chipSupermarket.setOnClickListener { performSearch("Supermarket") }
        binding.chipBahanKue.setOnClickListener { performSearch("Toko Bahan Kue") }
        binding.etSearchMarket.setOnEditorActionListener { v, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) { performSearch(v.text.toString()); true } else false
        }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            mMap.isMyLocationEnabled = true
            fusedLocationClient.lastLocation.addOnSuccessListener { loc ->
                loc?.let { mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(it.latitude, it.longitude), 14f)) }
            }
        } else { requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 100) }
    }

    private fun performSearch(query: String) {
        if (query.isEmpty()) return
        hideKeyboard()

        val geocoder = Geocoder(requireContext(), Locale.getDefault())

        // TRIK: Dapatkan nama kota agar hasil pencarian banyak dan akurat
        fusedLocationClient.lastLocation.addOnSuccessListener { loc ->
            val cityName = try {
                val currentAddr = geocoder.getFromLocation(loc?.latitude ?: 0.0, loc?.longitude ?: 0.0, 1)
                currentAddr?.get(0)?.subAdminArea ?: ""
            } catch (e: Exception) { "" }

            try {
                // Mencari "Pasar + Nama Kota" agar hasilnya muncul banyak (maxResults = 10)
                val addresses = geocoder.getFromLocationName("$query $cityName", 10)

                if (!addresses.isNullOrEmpty()) {
                    mMap.clear()
                    for (addr in addresses) {
                        mMap.addMarker(MarkerOptions()
                            .position(LatLng(addr.latitude, addr.longitude))
                            .title(addr.featureName ?: query))
                    }
                    marketAdapter.updateData(addresses) // Masukkan ke list
                    bottomSheetBehavior.state = BottomSheetBehavior.STATE_EXPANDED
                    mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(addresses[0].latitude, addresses[0].longitude), 14f))
                } else {
                    Toast.makeText(context, "Tidak ditemukan lokasi di $cityName", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Sistem sibuk, coba lagi", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun hideKeyboard() {
        val imm = requireActivity().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(view?.windowToken, 0)
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}