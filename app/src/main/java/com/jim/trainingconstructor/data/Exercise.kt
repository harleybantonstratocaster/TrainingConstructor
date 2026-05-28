package com.jim.trainingconstructor.data

data class Exercise(
    val id: String,
    val name: String,
    val category: String,
    val level: String,
    val equipment: String?,
    val primaryMuscles: List<String>,
    val previewImageUrl: String?,
) {
    val summary: String
        get() =
            listOfNotNull(
                primaryMuscles.firstOrNull()?.pretty(),
                equipment?.pretty(),
                level.pretty(),
            ).joinToString(" / ")
}

private fun String.pretty(): String =
    replaceFirstChar { firstChar ->
        if (firstChar.isLowerCase()) firstChar.titlecase() else firstChar.toString()
    }
