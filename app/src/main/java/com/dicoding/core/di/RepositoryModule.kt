package com.dicoding.core.di

import com.dicoding.celerates.core.di.DatabaseModule
import com.dicoding.core.domain.repository.IQuoteRepository
import com.dicoding.core.repository.QuoteRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module(includes = [NetworkModule::class, DatabaseModule::class])
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun provideQuoteRepository(quoteRepository: QuoteRepository): IQuoteRepository

}