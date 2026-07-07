package com.kklorenzotesta.rapidwheel.model

import kotlinx.serialization.Serializable

@Serializable
sealed interface Action {
    fun uniqueKey(): String
}

@Serializable
data class LaunchAppAction(
    val packageName: String,
    val activityName: String,
) : Action {
    override fun uniqueKey(): String = "LaunchAppAction:$packageName:$activityName"
}
