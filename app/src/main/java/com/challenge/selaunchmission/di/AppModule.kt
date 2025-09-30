package com.challenge.selaunchmission.di

import com.apollographql.apollo3.ApolloClient
import com.challenge.selaunchmission.common.data.DefaultDispatcherProvider
import com.challenge.selaunchmission.common.data.DispatcherProvider
import com.challenge.selaunchmission.domain.datasource.ApolloDataSource
import com.challenge.selaunchmission.data.datasource.remote.ApolloDataSourceImpl
import com.challenge.selaunchmission.domain.use_cases.GetLaunchInfoUseCase
import com.challenge.selaunchmission.domain.use_cases.GetLaunchInfoUseCaseImpl
import com.challenge.selaunchmission.domain.use_cases.GetLaunchesUseCase
import com.challenge.selaunchmission.domain.use_cases.GetLaunchesUseCaseImpl
import com.challenge.selaunchmission.domain.repository.LaunchRepository
import com.challenge.selaunchmission.data.repository.LaunchRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class AppModule {

    @Provides
    @Singleton
    fun provideGetLaunchesUseCase(
        launchRepository: LaunchRepository,
    ): GetLaunchesUseCase =
        GetLaunchesUseCaseImpl(launchRepository)

    @Provides
    @Singleton
    fun provideGetLaunchInfoUseCase(
        launchRepository: LaunchRepository,
    ): GetLaunchInfoUseCase =
        GetLaunchInfoUseCaseImpl(launchRepository)

    @Provides
    @Singleton
    fun provideApolloDataSource(
        apolloClient: ApolloClient,
    ): ApolloDataSource =
        ApolloDataSourceImpl(apolloClient)

    @Provides
    fun provideDispatchers(): DispatcherProvider {
        return DefaultDispatcherProvider()
    }

    @Provides
    @Singleton
    fun provideLaunchRepository(
        apolloDataSource: ApolloDataSource,
        dispatcherProvider: DispatcherProvider
    ): LaunchRepository =
        LaunchRepositoryImpl(apolloDataSource, dispatcherProvider)


}
