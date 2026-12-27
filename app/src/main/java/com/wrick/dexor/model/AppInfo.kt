package com.wrick.dexor.model

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.wrick.dexor.R

enum class InstallSource {
    SYSTEM, GOOGLE_PLAY, USER
}

enum class AppFilter {
    USER, SYSTEM
}

enum class SortMode {
    NAME, DEX_STATUS, SOURCE
}

enum class ShizukuState {
    NOT_RUNNING,
    NO_PERMISSION,
    READY
}

enum class CompileMode(
    val id: String,
    @StringRes val description: Int,
    val estimatedSecondsPerApp: Int
) {
    SPEED_PROFILE("speed-profile", R.string.mode_speed_profile, 20),
    VERIFY("verify", R.string.mode_verify, 5),
    SPACE("space", R.string.mode_space, 15),
    SPEED("speed", R.string.mode_speed, 30),
    EVERYTHING("everything", R.string.mode_everything, 60);

    companion object {
        val DEFAULT = SPEED_PROFILE
    }
}

data class BatchProgress(
    val completed: Int,
    val total: Int,
    val packageName: String,
    val mode: CompileMode
) {
    val remainingSeconds get() = (total - completed) * mode.estimatedSecondsPerApp
}

@Immutable
data class AppInfo(
    val name: String,
    val packageName: String,
    val source: InstallSource,
    val dexStatus: String,
    val dexReason: String,
    val lastUpdateTime: Long,
    val lastStatusChangeTime: Long? = null,
    val lastCompilationTime: Long? = null,
    val versionName: String,
    val versionCode: Long,
    val targetSdk: Int,
    val minSdk: Int?,
    val codePath: String?,
    val dataDir: String?
)

