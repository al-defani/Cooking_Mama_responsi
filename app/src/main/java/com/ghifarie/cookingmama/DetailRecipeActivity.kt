package com.ghifarie.cookingmama

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.ghifarie.cookingmama.databinding.ActivityDetailRecipeBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class DetailRecipeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailRecipeBinding
    private var currentRecipe: Recipe? = null
    private var isFavorite = false
    private var isBookmarked = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailRecipeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1️⃣ Ambil data dari Intent
        currentRecipe = intent.getParcelableExtra("EXTRA_RECIPE")

        // 2️⃣ Tampilkan data resep
        currentRecipe?.let { recipe ->
            binding.tvDetailName.text = recipe.name
            binding.tvInstructions.text = recipe.instructions

            Glide.with(this)
                .load(recipe.imageUrl)
                .placeholder(R.drawable.food_image)
                .into(binding.ivDetailImage)


            updateFavoriteIcon(isFavorite)

        }

        // 3️⃣ Tombol Back
        binding.btnBackDetail.setOnClickListener { finish() }

        // 4️⃣ Tombol Share
        binding.btnShare.setOnClickListener {
            val shareText = "Coba resep ini: ${currentRecipe?.name}\n\n${currentRecipe?.instructions}"
            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, shareText)
                type = "text/plain"
            }
            startActivity(Intent.createChooser(sendIntent, "Bagikan Resep ke:"))
        }

        // ⭐ 5️⃣ TOMBOL FAVORITE (SUKA)
        binding.btnFavorite.setOnClickListener {
            currentRecipe?.let { recipe ->
                isFavorite = FavoriteManager.toggleFavorite(this, recipe)
                updateFavoriteIcon(isFavorite)

                Toast.makeText(
                    this,
                    if (isFavorite) "Ditambahkan ke Suka" else "Dihapus dari Suka",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }


        // 7️⃣ Tombol Kirim Review
        binding.btnSendReview.setOnClickListener {
            sendReview()
        }
    }

    // ================= HELPER ICON =================

    private fun updateFavoriteIcon(isFav: Boolean) {
        binding.btnFavorite.setImageResource(
            if (isFav) R.drawable.ic_star_filled
            else R.drawable.ic_star_border
        )
    }


    // ================= REVIEW =================

    private fun sendReview() {
        val reviewText = binding.etReview.text.toString()
        if (reviewText.isEmpty()) {
            Toast.makeText(this, "Tulis ulasan dulu!", Toast.LENGTH_SHORT).show()
            return
        }

        val user = FirebaseAuth.getInstance().currentUser
        val recipeId = currentRecipe?.id ?: return

        val database = FirebaseDatabase.getInstance()
        val reviewRef = database.getReference("reviews").child(recipeId).push()

        val reviewData = mapOf(
            "userId" to (user?.uid ?: "anonymous"),
            "text" to reviewText,
            "timestamp" to System.currentTimeMillis()
        )

        reviewRef.setValue(reviewData)
            .addOnSuccessListener {
                Toast.makeText(this, "Ulasan terkirim!", Toast.LENGTH_SHORT).show()
                binding.etReview.text.clear()
            }
    }
}