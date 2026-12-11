package ooo.cron.crontravel.app

import android.content.Context
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import by.kirich1409.viewbindingdelegate.viewBinding
import com.example.crontravel.R
import com.example.crontravel.databinding.ActivityAppBinding
import com.github.terrakok.cicerone.NavigatorHolder
import ooo.cron.medictour.core.ui.base.ProviderViewModelFactory
import javax.inject.Inject

class AppActivity : AppCompatActivity() {

    @Inject
    lateinit var navigatorHolder: NavigatorHolder

    @Inject
    lateinit var snackbarFactory: ooo.cron.crontravel.app.AppSnackbarFactory


    @Inject
    protected lateinit var viewModelFactory: ProviderViewModelFactory<ooo.cron.crontravel.app.AppViewModel>

    private val viewModel: ooo.cron.crontravel.app.AppViewModel by viewModels(factoryProducer = { viewModelFactory })

//    private var navigator: Navigator? = null

    private val binding: ActivityAppBinding by viewBinding(ActivityAppBinding::bind)

    private val currentScreen: Fragment?
        get() = supportFragmentManager.findFragmentById(R.id.fcv_activity)

    private var isBackPressed: Boolean = false

    override fun attachBaseContext(newBase: Context?) {
        super.attachBaseContext(newBase)
//        MedictourApp.getActivityComponent().inject(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
//        navigator = Navigator(this, R.id.fcv_activity)
//        currentScreen ?: viewModel.showStartScreen()
    }

    override fun onResumeFragments() {
        super.onResumeFragments()
//        navigator?.let { navigatorHolder.setNavigator(it) }
    }

    override fun onPause() {
        super.onPause()
        navigatorHolder.removeNavigator()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        when {
            supportFragmentManager.backStackEntryCount > 0 || isBackPressed -> super.onBackPressed()
            else -> showExitToast()
        }
    }

    private fun showExitToast() {
        isBackPressed = true
        snackbarFactory.exit(binding.root) {
            isBackPressed = false
        }.show()
    }
}