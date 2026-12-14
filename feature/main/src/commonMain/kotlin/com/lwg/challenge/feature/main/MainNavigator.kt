package com.lwg.challenge.feature.main

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.lwg.challenge.navigation.NavigateAction
import com.lwg.challenge.navigation.Route

class MainNavigator(
    private val backStack: NavBackStack<NavKey>,
) : NavigateAction {

    override fun navigateTo(route: Route) {
        backStack.add(route)
    }

    override fun popBackStack() {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        }
    }

    override fun popTo(route: Route) {
        val index = backStack.indexOfLast { it == route }
        if (index >= 0) {
            while (backStack.lastIndex > index) {
                backStack.removeAt(backStack.lastIndex)
            }
        }
    }

    override fun replace(route: Route) {
        // 아래가 이미 같은 화면이면 교체하지 않고 내려가 같은 화면 두 겹을 막는다.
        if (backStack.getOrNull(backStack.lastIndex - 1) == route) {
            popBackStack()
            return
        }
        backStack[backStack.lastIndex] = route
    }

    override fun switchTab(route: Route) {
        backStack.clear()
        backStack.add(route)
    }
}
