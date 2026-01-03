package com.ghifarie.cookingmama

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.ghifarie.cookingmama.databinding.ItemRecipeBinding

class RecipeAdapter(private val recipeList: List<Recipe>) :
    RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder>() {

    class RecipeViewHolder(val binding: ItemRecipeBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): RecipeViewHolder {
        val binding = ItemRecipeBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return RecipeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecipeViewHolder, position: Int) {
        val recipe = recipeList[position]
        val context = holder.itemView.context

        // ===== DATA =====
        holder.binding.tvRecipeName.text = recipe.name
        holder.binding.tvRating.text = recipe.rating

        Glide.with(context)
            .load(recipe.imageUrl)
            .placeholder(R.drawable.food_image)
            .into(holder.binding.ivRecipeImage)

        // ===== STATUS FAVORITE =====
        val isFavorite = FavoriteManager.isFavorite(context, recipe.id)
        holder.binding.ivFavorite.setImageResource(
            if (isFavorite) R.drawable.ic_star_filled
            else R.drawable.ic_star_border
        )

        // ===== KLIK BINTANG (TOGGLE) =====
        holder.binding.ivFavorite.setOnClickListener {
            val newState = FavoriteManager.toggleFavorite(context, recipe)

            holder.binding.ivFavorite.setImageResource(
                if (newState) R.drawable.ic_star_filled
                else R.drawable.ic_star_border
            )
        }




        // ===== DETAIL =====
        holder.itemView.setOnClickListener {
            val intent = Intent(context, DetailRecipeActivity::class.java)
            intent.putExtra("EXTRA_RECIPE", recipe)
            context.startActivity(intent)
        }
    }


    override fun getItemCount(): Int = recipeList.size
}
