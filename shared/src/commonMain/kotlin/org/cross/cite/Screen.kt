package org.cross.cite

sealed interface Screen {
    data object List : Screen
    data object Favorites : Screen
    data class Detail(val doi: String) : Screen
}
