package com.tallyon.app.player.di

import com.tallyon.app.player.data.repository.PlayerRepositoryImpl
import com.tallyon.app.player.domain.repository.PlayerRepository
import com.tallyon.app.player.domain.usecase.AddPlayerUseCase
import com.tallyon.app.player.domain.usecase.ClearPlayersUseCase
import com.tallyon.app.player.domain.usecase.DeletePlayerUseCase
import com.tallyon.app.player.domain.usecase.ObserveLeaderboardUseCase
import com.tallyon.app.player.domain.usecase.ObservePlayersUseCase
import com.tallyon.app.player.presentation.leaderboard.viewmodel.LeaderboardViewModel
import com.tallyon.app.player.presentation.roster.viewmodel.AddPlayerViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val playerModule = module {
    singleOf(::PlayerRepositoryImpl).bind<PlayerRepository>()

    factoryOf(::AddPlayerUseCase)
    factoryOf(::DeletePlayerUseCase)
    factoryOf(::ClearPlayersUseCase)
    factoryOf(::ObservePlayersUseCase)
    factoryOf(::ObserveLeaderboardUseCase)

    viewModelOf(::AddPlayerViewModel)
    viewModelOf(::LeaderboardViewModel)
}
