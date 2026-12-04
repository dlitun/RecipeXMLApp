package com.example.recipesapp.ui

import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.recipesapp.R
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

internal fun Fragment.loadWhileResumed(errors: SharedFlow<Unit>, load: () -> Job) {
    val owner = viewLifecycleOwner
    owner.lifecycleScope.launch {
        owner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            launch(start = CoroutineStart.UNDISPATCHED) {
                errors.collect {
                    Toast.makeText(requireContext(), R.string.data_load_error, Toast.LENGTH_SHORT).show()
                }
            }

            val request = load()
            try {
                request.join()
            } finally {
                request.cancel()
            }
        }
    }
}
