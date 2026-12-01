package com.roomsoundmonitor.app

internal data class ConsecutiveHitState(
    val group: String? = null,
    val count: Int = 0
)

internal object ConsecutiveHitPolicy {
    fun next(state: ConsecutiveHitState, group: String): ConsecutiveHitState {
        return if (state.group == group) {
            state.copy(count = state.count + 1)
        } else {
            ConsecutiveHitState(group = group, count = 1)
        }
    }
}
