package com.example.coockly.data.remote

import com.example.coockly.data.remote.dto.IngredientDto
import com.example.coockly.data.remote.dto.MealDto
import com.google.gson.Gson
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import java.lang.reflect.Type

/**
 * Teaches Gson how to read a meal (Adapter pattern).
 * The API sends the ingredients as 40 loose keys (strIngredient1..20 and strMeasure1..20),
 * with "" or null in the unused ones. Here we turn them into one clean list.
 */
class MealDtoDeserializer : JsonDeserializer<MealDto> {

    // A plain Gson (without this deserializer) for the normal fields.
    // Using the context instead would call this same class again: infinite recursion.
    private val plainGson = Gson()

    override fun deserialize(
        json: JsonElement,
        typeOfT: Type,
        context: JsonDeserializationContext
    ): MealDto {
        val jsonObject = json.asJsonObject
        val meal = plainGson.fromJson(jsonObject, MealDto::class.java) // @SerializedName fields
        return meal.copy(ingredients = readIngredients(jsonObject))
    }

    /** Keeps only the slots that have an ingredient name; the measure may be empty. */
    private fun readIngredients(json: JsonObject): List<IngredientDto> =
        (1..MAX_INGREDIENTS).mapNotNull { index ->
            val name = json.stringOrNull("strIngredient$index")
            if (name.isNullOrBlank()) null
            else IngredientDto(name.trim(), json.stringOrNull("strMeasure$index")?.trim().orEmpty())
        }

    /** Missing key or JSON null -> Kotlin null. */
    private fun JsonObject.stringOrNull(key: String): String? =
        get(key)?.takeIf { !it.isJsonNull }?.asString

    private companion object {
        const val MAX_INGREDIENTS = 20
    }
}
