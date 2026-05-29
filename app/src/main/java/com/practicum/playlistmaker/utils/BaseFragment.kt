package com.practicum.playlistmaker.utils

import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModel
import androidx.viewbinding.ViewBinding

/**
 * Base Fragment class that provides common fragment patterns.
 * Eliminates repetitive fragment boilerplate code across the application.
 *
 * Type parameter:
 * @param VB The ViewBinding class for this fragment
 * @param VM The ViewModel class associated with this fragment
 *
 * Features:
 * - Safe view binding with lifecycle awareness
 * - Common lifecycle methods
 * - ViewModel injection support
 *
 * Usage:
 * class MyFragment : BaseFragment<MyFragmentBinding, MyViewModel>() {
 *     override fun createBinding(view: View) = MyFragmentBinding.bind(view)
 *     
 *     override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
 *         super.onViewCreated(view, savedInstanceState)
 *         // Your initialization code
 *     }
 * }
 */
abstract class BaseFragment<VB : ViewBinding, VM : ViewModel> : Fragment() {
    
    /**
     * ViewModel instance (can be null before initialization)
     */
    protected var viewModel: VM? = null

    /**
     * Binding instance (can be null after onDestroyView)
     */
    protected var binding: VB? = null

    /**
     * Safe way to access binding - always non-null in onViewCreated until onDestroyView
     */
    protected val safeBinding: VB
        get() = binding ?: throw IllegalStateException("Binding is not initialized")

    /**
     * Clean up binding references to prevent memory leaks
     * Call this in onDestroyView
     */
    protected fun destroyBinding() {
        binding = null
    }
}
