package com.tallyon.app.match.di

import com.tallyon.app.match.data.repository.GameRepositoryImpl
import com.tallyon.app.match.data.repository.HistoryRepositoryImpl
import com.tallyon.app.match.data.repository.MatchPlayerRepositoryImpl
import com.tallyon.app.match.domain.repository.GameRepository
import com.tallyon.app.match.domain.repository.HistoryRepository
import com.tallyon.app.match.domain.repository.MatchPlayerRepository
import com.tallyon.app.match.domain.usecase.AddNewGameUseCase
import com.tallyon.app.match.domain.usecase.AdjustScoreUseCase
import com.tallyon.app.match.domain.usecase.CompleteActiveGameUseCase
import com.tallyon.app.match.domain.usecase.LockRoundUseCase
import com.tallyon.app.match.domain.usecase.ObserveActiveGameUseCase
import com.tallyon.app.match.domain.usecase.ObserveMatchHistoryUseCase
import com.tallyon.app.match.domain.usecase.ObserveMatchPlayersUseCase
import com.tallyon.app.match.presentation.active.viewmodel.MatchViewModel
import com.tallyon.app.match.presentation.history.viewmodel.HistoryViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val matchModule = module {
    singleOf(::GameRepositoryImpl).bind<GameRepository>()
    singleOf(::MatchPlayerRepositoryImpl).bind<MatchPlayerRepository>()
    singleOf(::HistoryRepositoryImpl).bind<HistoryRepository>()

    factoryOf(::AddNewGameUseCase)
    factoryOf(::AdjustScoreUseCase)
    factoryOf(::LockRoundUseCase)
    factoryOf(::CompleteActiveGameUseCase)
    factoryOf(::ObserveActiveGameUseCase)
    factoryOf(::ObserveMatchPlayersUseCase)
    factoryOf(::ObserveMatchHistoryUseCase)

    viewModelOf(::MatchViewModel)
    viewModelOf(::HistoryViewModel)
}
