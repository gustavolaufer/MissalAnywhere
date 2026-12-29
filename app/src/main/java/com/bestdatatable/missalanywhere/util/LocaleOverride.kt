package com.bestdatatable.missalanywhere.util

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

/**
 * Returns a Context whose resources resolve against [localeTag], regardless of the device's
 * system language. Lets the app's own UI follow an in-app language choice independently of
 * the user's system locale, without recreating the Activity.
 */
fun Context.withLocale(localeTag: String): Context {
    val locale = Locale.forLanguageTag(localeTag)
    val configuration = Configuration(resources.configuration)
    configuration.setLocale(locale)
    return createConfigurationContext(configuration)
}
