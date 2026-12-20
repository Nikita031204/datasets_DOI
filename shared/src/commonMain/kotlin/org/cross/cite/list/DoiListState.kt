package org.cross.cite.list

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import org.cross.cite.ui.model.DoiCardUi

enum class DoiListPhase { Loading, Content, Error }
enum class DoiPagePhase { Idle, Loading, Error }

@Immutable
data class DoiListState(
    val items: ImmutableList<DoiCardUi> = persistentListOf(),
    val total: Int = 0,
    val searchQuery: String = "",
    val phase: DoiListPhase = DoiListPhase.Loading,
    val pagePhase: DoiPagePhase = DoiPagePhase.Idle,
    val hasMore: Boolean = false,
    val fromCache: Boolean = false,
)
