package com.oglcnkrty.feature.home.di

import com.oglcnkrty.feature.home.detail.ArticleDetailViewModel
import com.oglcnkrty.feature.home.feed.HomeViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val homeModule = module {
    viewModelOf(::HomeViewModel)
    viewModel { parameters -> ArticleDetailViewModel(parameters.get(), get()) }
}
