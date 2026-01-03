package com.ghifarie.cookingmama

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.ghifarie.cookingmama.databinding.FragmentHomeBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import com.google.firebase.auth.FirebaseAuth

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var recipeAdapter: RecipeAdapter
    private lateinit var historyAdapter: SearchHistoryAdapter

    private val recipeList = ArrayList<Recipe>()
    private val historyList = ArrayList<String>()

    private lateinit var sharedPreferences: SharedPreferences
    private val PREF_NAME = "SearchHistoryPref"
    private val KEY_HISTORY = "history_items"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val user = FirebaseAuth.getInstance().currentUser
        val username = user?.displayName ?: "Koki"
        binding.tvHeaderTitle.text = "Halo, $username!"

        sharedPreferences =
            requireContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

        setupRecipeRecyclerView()
        setupHistoryRecyclerView()

        loadHistory()
        fetchRecipesFromApi("chicken")

        binding.etSearch.setOnFocusChangeListener { _, hasFocus ->
            showHistoryMode(hasFocus)
        }

        binding.etSearch.setOnEditorActionListener { textView, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                performSearch(textView.text.toString().trim())
                true
            } else false
        }

        binding.inputLayoutSearch.setEndIconOnClickListener {
            performSearch(binding.etSearch.text.toString().trim())
        }
    }

    // =================== TRANSLASI QUERY ===================
    private fun translateToApiKeyword(query: String): String {
        return when (query.lowercase()) {
            "ayam" -> "chicken"
            "sapi" -> "beef"
            "ikan" -> "fish"
            "udang" -> "shrimp"
            "kambing" -> "lamb"
            "nasi" -> "rice"
            else -> query
        }
    }

    // =================== SEARCH ===================
    private fun performSearch(query: String) {
        if (query.isNotEmpty()) {

            saveToHistory(query)
            binding.etSearch.clearFocus()
            hideKeyboard()

            val apiQuery = translateToApiKeyword(query)

            val intent = Intent(context, SearchResultActivity::class.java)
            intent.putExtra("EXTRA_QUERY", apiQuery)
            startActivity(intent)

        } else {
            Toast.makeText(context, "Ketik nama makanan dulu", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupRecipeRecyclerView() {
        recipeAdapter = RecipeAdapter(recipeList)
        binding.rvPopularRecipes.apply {
            layoutManager = GridLayoutManager(context, 2)
            adapter = recipeAdapter
            isNestedScrollingEnabled = false
        }
    }

    private fun setupHistoryRecyclerView() {
        historyAdapter = SearchHistoryAdapter(
            historyList,
            onItemClick = {
                binding.etSearch.setText(it)
                performSearch(it)
            },
            onDeleteClick = { removeFromHistory(it) }
        )
        binding.rvSearchHistory.layoutManager = LinearLayoutManager(context)
        binding.rvSearchHistory.adapter = historyAdapter
    }

    private fun showHistoryMode(show: Boolean) {
        binding.layoutHomeContent.visibility = if (show) View.GONE else View.VISIBLE
        binding.layoutSearchHistory.visibility = if (show) View.VISIBLE else View.GONE
    }

    private fun loadHistory() {
        val historyString = sharedPreferences.getString(KEY_HISTORY, "") ?: ""
        if (historyString.isNotEmpty()) {
            historyList.clear()
            historyList.addAll(historyString.split(","))
            historyAdapter.notifyDataSetChanged()
        }
    }

    private fun saveToHistory(query: String) {
        historyList.remove(query)
        historyList.add(0, query)
        if (historyList.size > 5) historyList.removeLast()
        saveListToPrefs()
        historyAdapter.notifyDataSetChanged()
    }

    private fun removeFromHistory(query: String) {
        historyList.remove(query)
        saveListToPrefs()
        historyAdapter.notifyDataSetChanged()
    }

    private fun saveListToPrefs() {
        sharedPreferences.edit()
            .putString(KEY_HISTORY, historyList.joinToString(","))
            .apply()
    }

    private fun fetchRecipesFromApi(query: String) {
        binding.progressBar.visibility = View.VISIBLE

        ApiConfig.getApiService().searchRecipes(query)
            .enqueue(object : Callback<RecipeResponse> {
                override fun onResponse(
                    call: Call<RecipeResponse>,
                    response: Response<RecipeResponse>
                ) {
                    if (!isAdded) return
                    binding.progressBar.visibility = View.GONE
                    recipeList.clear()
                    response.body()?.meals?.let { recipeList.addAll(it) }
                    recipeAdapter.notifyDataSetChanged()
                }

                override fun onFailure(call: Call<RecipeResponse>, t: Throwable) {
                    if (!isAdded) return
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(context, "Gagal memuat data", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun hideKeyboard() {
        val imm =
            requireActivity().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(view?.windowToken, 0)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
