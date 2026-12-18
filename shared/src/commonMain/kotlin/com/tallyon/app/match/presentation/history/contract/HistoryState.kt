package com.tallyon.app.match.presentation.history.contract

import com.tallyon.app.core.presentation.base.UiState
import com.tallyon.app.match.domain.model.MatchRecord

data class HistoryState(
    val matchRecords: List<MatchRecord> = emptyList(),
) : UiState
