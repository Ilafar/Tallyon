package com.tallyon.app.core.domain.usecase

import com.tallyon.app.core.domain.error.AppError
import com.tallyon.app.core.domain.error.AppResult

abstract class BaseUseCase<in Params, out OutData, out OutError : AppError> {
    abstract suspend operator fun invoke(params: Params): AppResult<OutData, OutError>
}

object NoParams
