package com.tallyon.app.app.di

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.tallyon.app.app.bridge.MatchRosterGatewayImpl
import com.tallyon.app.app.local.AppDatabase
import com.tallyon.app.app.local.DatabaseFactory
import com.tallyon.app.match.domain.gateway.MatchRosterGateway
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

expect val platformModule: Module

val appModule = module {
    single {
        get<DatabaseFactory>().create()
            .setDriver(BundledSQLiteDriver())
            .build()
    }

    single { get<AppDatabase>().playerDao() }
    single { get<AppDatabase>().gameDao() }
    single { get<AppDatabase>().activeMatchPlayerDao() }
    single { get<AppDatabase>().historyDao() }

    singleOf(::MatchRosterGatewayImpl).bind<MatchRosterGateway>()
}
