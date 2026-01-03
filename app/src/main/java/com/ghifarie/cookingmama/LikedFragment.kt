package com.ghifarie.cookingmama

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.ghifarie.cookingmama.databinding.FragmentLikedBinding

class LikedFragment : Fragment() {

    private var _binding: FragmentLikedBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLikedBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Setup RecyclerView
        // Pastikan di fragment_liked.xml ada RecyclerView dengan id: rvLikedRecipes
        binding.rvLikedRecipes.layoutManager = LinearLayoutManager(context)

        // Nanti tambahkan adapter di sini, contoh:
        // binding.rvLikedRecipes.adapter = RecipeAdapter(daftarResepDisukai)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
