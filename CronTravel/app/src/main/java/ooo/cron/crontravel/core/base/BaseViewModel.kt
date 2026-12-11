package ooo.cron.medictour.core.ui.base

import android.os.Bundle
import android.os.Parcelable
import androidx.annotation.CallSuper
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineScope

import timber.log.Timber
import java.io.Closeable
import javax.inject.Inject
import kotlin.coroutines.CoroutineContext

abstract class BaseViewModel : ViewModel(), Closeable, CoroutineScope {

    override val coroutineContext: CoroutineContext
        get() = viewModelScope.coroutineContext

    @Inject
    lateinit var router: Router

    protected val isForResult
        get() = requestCode != null
    private var requestCode: Int? = null

    private var isArgumentsObtained = false

    @Volatile
    private var isClosed: Boolean = false

    fun takeArguments(arguments: Bundle?) {
        if (!isArgumentsObtained) {
            isArgumentsObtained = true
            requestCode = router.getRequestCode(arguments)
            obtainArguments(arguments)
        }
    }

    open fun obtainArguments(arguments: Bundle?) = Unit

    @CallSuper
    override fun onCleared() {
        super.onCleared()
        requestCode?.let { setCancelResult(close = false, removeListener = false) }
        isClosed = true
    }

    override fun close() {
        if (!isClosed) {
            isClosed = true
            router.exit()
        }
    }

    fun onError(throwable: Throwable) {
        Timber.e(throwable)
    }

    protected fun setOkResult(data: Bundle? = null, close: Boolean = true, removeListener: Boolean = true) =
        setResult(RESULT_OK, data, close, removeListener)

    protected fun setCancelResult(data: Bundle? = null, close: Boolean = true, removeListener: Boolean = true) =
        setResult(RESULT_CANCELED, data, close, removeListener)

    protected fun setResult(resultCode: Int, data: Bundle? = null, close: Boolean = true, removeListener: Boolean = true) {
        if (close) {
            close()
        }
        requestCode?.let { router.setResult(it, resultCode, data, removeListener) }
    }

    protected fun unregisterResultListener() {
        requestCode?.let { router.unregisterResultListener(it) }
    }

    protected inline fun <reified T : Parcelable> Bundle?.getData() = requireNotNull(this).getParcelableCompat<T>(Extras.DATA_KEY)!!

    protected fun Bundle?.getId() = requireNotNull(this).getString(Extras.ID_KEY)!!

}