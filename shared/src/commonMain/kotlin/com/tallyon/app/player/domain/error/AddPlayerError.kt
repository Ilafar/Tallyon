package com.tallyon.app.player.domain.error

import com.tallyon.app.core.domain.error.AppError
import com.tallyon.app.core.domain.error.DataError

sealed interface AddPlayerError : AppError {
    data object BlankName : AddPlayerError
    data object NameTooLong : AddPlayerError
    data class Data(val error: DataError) : AddPlayerError
}
