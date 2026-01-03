package com.ghifarie.cookingmama

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.ghifarie.cookingmama.databinding.FragmentProfileBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.android.material.tabs.TabLayoutMediator

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Load data saat pertama kali dibuka
        updateUI()
        binding.btnLogout.setOnClickListener {
            FirebaseAuth.getInstance().signOut()

            val intent = Intent(requireContext(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
        // 2. Tombol Settings
//        binding.btnMenuSettings.setOnClickListener {
//            val intent = Intent(activity, SettingsActivity::class.java)
//            startActivity(intent)
//        }
//
        // 3. Tombol Edit Profil
        binding.btnEditProfile.setOnClickListener {
            val intent = Intent(activity, EditProfileActivity::class.java)
            startActivity(intent)
        }

        // ===== TAB & VIEWPAGER =====
        val adapter = ProfilePagerAdapter(this)
        binding.viewPager.adapter = adapter

        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            when (position) {
                0 -> {
                    tab.text = "Suka"
                    tab.setIcon(R.drawable.ic_star_filled)
                }
            }
        }.attach()
    } // <--- Tanda kurung kurawal penutup onViewCreated

    // PERBAIKAN: Tanda kurung kurawal '}' yang berlebih di sini SUDAH DIHAPUS.

    // Dipanggil otomatis saat user kembali dari halaman Edit
    override fun onResume() {
        super.onResume()
        updateUI()
    }

    private fun updateUI() {
        val user = FirebaseAuth.getInstance().currentUser
        val sharedPref = requireContext().getSharedPreferences("UserProfile", Context.MODE_PRIVATE)

        if (user != null) {
            // 1. TAMPILKAN NAMA (Dari Firebase)
            val name = user.displayName
            binding.tvProfileName.text = if (name.isNullOrEmpty()) "Pengguna" else name

            // 2. TAMPILKAN FOTO (Dari Firebase)
            if (user.photoUrl != null) {
                Glide.with(this)
                    .load(user.photoUrl)
                    .circleCrop()
                    .into(binding.ivProfilePhoto)
            }

            // 3. AMBIL DATA DARI MEMORI HP (Shared Preferences)
            val savedID = sharedPref.getString("KEY_ID", "")
            val savedBio = sharedPref.getString("KEY_BIO", "Belum ada bio.")

            // -------------------------------------------------------------
            // PERUBAHAN DI SINI:
            // Kita pasang USERNAME (ID) di TextView yang posisinya di bawah nama.
            // (Asumsi di XML ID-nya masih 'tvProfileEmail' atau 'tvProfileID')
            // -------------------------------------------------------------

            // Jika ID kosong, kita kasih default, misal "@koki_hebat"
            val displayID = if (savedID.isNullOrEmpty()) "@pengguna_baru" else savedID

            // Tempel ID ke TextView di bawah nama
            // Pastikan ID ini sesuai dengan ID TextView kedua di layout kamu
            binding.tvProfileUsername.text = displayID

            // Opsional: Ubah warna teks username jadi abu-abu agar terlihat seperti ID
            // binding.tvProfileEmail.setTextColor(Color.GRAY)

            // 4. TAMPILKAN BIO
            binding.tvProfileBio.text = savedBio
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
