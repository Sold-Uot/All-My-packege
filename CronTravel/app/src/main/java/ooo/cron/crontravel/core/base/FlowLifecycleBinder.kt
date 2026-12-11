package ooo.cron.medictour.core.ui.base

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleCoroutineScope
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import ooo.cron.medictour.core.utils.lang.runSuspendCatching
import timber.log.Timber
import kotlin.coroutines.CoroutineContext

interface FlowLifecycleBinder : CoroutineScope {

    val lifecycleOwner: LifecycleOwner

    val scope: LifecycleCoroutineScope
        get() = lifecycleOwner.lifecycleScope

    override val coroutineContext: CoroutineContext
        get() = lifecycleOwner.lifecycleScope.coroutineContext

    suspend fun <T> Flow<T>.safeCollect(
        action: suspend (value: T) -> Unit = {},
        onError: (Throwable) -> Unit = ::onError,
    ) {
        catch { onError(it) }
            .collect(action)
    }

    fun <T> Flow<T>.collectLaunched(action: suspend (value: T) -> Unit) = collectLaunched(action, ::onError)

    fun <T> Flow<T>.collectLaunched(
        action: suspend (value: T) -> Unit,
        onError: (Throwable) -> Unit,
    ) = scope.launch { safeCollect(action, onError) }

    fun <T> Flow<T>.collectOnLifecycle(
        state: Lifecycle.State,
        action: suspend (value: T) -> Unit,
        onError: (Throwable) -> Unit,
    ) {
        scope.launch {
            lifecycleOwner.repeatOnLifecycle(state) {
                safeCollect(action, onError)
            }
        }
    }

    fun <T> Flow<T>.collectOnCreate(
        action: suspend (value: T) -> Unit,
        onError: (Throwable) -> Unit,
    ) = collectOnLifecycle(Lifecycle.State.CREATED, action, onError)

    fun <T> Flow<T>.collectOnCreate(action: suspend (value: T) -> Unit) = collectOnCreate(action, ::onError)

    fun <T> Flow<T>.collectOnStart(
        action: suspend (value: T) -> Unit,
        onError: (Throwable) -> Unit,
    ) = collectOnLifecycle(Lifecycle.State.STARTED, action, onError)

    fun <T> Flow<T>.collectOnStart(action: suspend (value: T) -> Unit) = collectOnStart(action, ::onError)

    fun <T> Flow<T>.collectOnResume(
        action: suspend (value: T) -> Unit,
        onError: (Throwable) -> Unit,
    ) = collectOnLifecycle(Lifecycle.State.RESUMED, action, onError)

    fun <T> Flow<T>.collectOnResume(action: suspend (value: T) -> Unit) = collectOnResume(action, ::onError)

    fun onError(throwable: Throwable) = Timber.e(throwable)

    fun <T> CoroutineScope.launchSuspendCatching(
        onSuccess: suspend (T) -> Unit = {},
        onFailure: suspend (Throwable) -> Unit = { onError(it) },
        action: suspend () -> T
    ): Job = launch {
        runSuspendCatching { action() }
            .onSuccess { onSuccess(it) }
            .onFailure { onFailure(it) }
    }
}