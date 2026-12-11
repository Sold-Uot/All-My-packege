package ooo.cron.medictour.core.ui.base

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.annotation.LayoutRes
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.createViewModelLazy
import androidx.lifecycle.LifecycleOwner
import javax.inject.Inject
import kotlin.reflect.KClass

abstract class BaseFragment<VM : BaseViewModel>(
    viewModelClass: KClass<VM>,
    @LayoutRes layoutId: Int = 0,
) : Fragment(layoutId), FlowLifecycleBinder {

    override val lifecycleOwner: LifecycleOwner
        get() = viewLifecycleOwner

    protected val appCompatActivity: AppCompatActivity
        get() = activity as AppCompatActivity

    @Inject
    protected lateinit var viewModelFactory: ProviderViewModelFactory<VM>

    protected val viewModel: VM by createViewModelLazy(
        viewModelClass = viewModelClass,
        storeProducer = { this.viewModelStore },
        factoryProducer = { viewModelFactory },
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        injectDependencies()
        super.onCreate(savedInstanceState)

        handleArguments()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) =
        super.onCreateView(inflater, container, savedInstanceState)

//            ?.also { offsetViewByInsets(it) }

    override fun onError(throwable: Throwable) {
        viewModel.onError(throwable)
    }

    protected abstract fun injectDependencies()

    protected open fun handleArguments() {
        viewModel.takeArguments(arguments)
    }
}