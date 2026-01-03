package com.ghifarie.cookingmama

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class Recipe(
    @SerializedName("idMeal")
    val id: String,

    @SerializedName("strMeal")
    val name: String,

    @SerializedName("strMealThumb")
    val imageUrl: String,

    @SerializedName("strInstructions")
    val instructions: String,

    val rating: String? = "4.5"
) : Parcelable
