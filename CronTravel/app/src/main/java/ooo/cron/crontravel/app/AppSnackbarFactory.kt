package ooo.cron.crontravel.app

import android.view.View
import com.example.crontravel.R
import com.google.android.material.snackbar.BaseTransientBottomBar
import com.google.android.material.snackbar.Snackbar
import javax.inject.Inject

class AppSnackbarFactory @Inject constructor() {

    fun exit(rootView: View, onDismiss: () -> Unit): Snackbar {
        return Snackbar.make(rootView, R.string.exit_confirmation_message, Snackbar.LENGTH_LONG)
            .addCallback(
                object : BaseTransientBottomBar.BaseCallback<Snackbar>() {
                    override fun onDismissed(transientBottomBar: Snackbar?, event: Int) {
                        onDismiss.invoke()
                    }
                })
    }

}
