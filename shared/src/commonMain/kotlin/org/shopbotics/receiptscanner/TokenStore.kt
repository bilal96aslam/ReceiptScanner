package org.shopbotics.receiptscanner

import com.russhwolf.settings.Settings

object TokenStore {
    private val settings: Settings by lazy { Settings() }
    private const val KEY = "auth_token"

    var token: String?
        get() = settings.getStringOrNull(KEY)
        set(value) {
            if (value == null) settings.remove(KEY)
            else settings.putString(KEY, value)
        }

    fun clear() {
        settings.remove(KEY)
    }
}