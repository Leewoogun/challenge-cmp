package com.lwg.challenge.navigation

import androidx.compose.runtime.compositionLocalOf

interface NavigateAction {
    fun navigateTo(route: Route)
    fun popBackStack()
    fun popTo(route: Route)

    /** 맨 위 화면을 [route] 로 바꾼다 — 뒤로 하면 바뀐 화면이 아니라 그 아래 화면으로 간다. */
    fun replace(route: Route)
    fun switchTab(route: Route)
}

val LocalNavigateAction = compositionLocalOf<NavigateAction> {
    error("No NavigateAction provided")
}
