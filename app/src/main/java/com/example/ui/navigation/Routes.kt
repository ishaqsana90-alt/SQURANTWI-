package com.example.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
object SplashRoute

@Serializable
object HomeRoute

@Serializable
data class SurahDetailRoute(val surahNumber: Int)

@Serializable
object FullPlayerRoute

@Serializable
object BuiltInLibraryRoute

@Serializable
object DownloadedLibraryRoute

@Serializable
object AbExtractionRoute

@Serializable
object DonationRoute

@Serializable
data class DonationCheckoutRoute(
    val method: String,
    val amountGhs: String
)

@Serializable
object ContactUsRoute

@Serializable
object SettingsRoute

@Serializable
object AppInfoRoute
