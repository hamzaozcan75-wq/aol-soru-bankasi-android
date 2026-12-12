package com.hamzaozcan.aol.ui

import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import androidx.annotation.LayoutRes
import androidx.fragment.app.Fragment
import com.hamzaozcan.aol.MainActivity
import com.hamzaozcan.aol.R
import com.hamzaozcan.aol.data.Store

abstract class BaseFragment(@LayoutRes layout: Int) : Fragment(layout) {

    protected val store: Store
        get() = (requireActivity() as MainActivity).store

    protected fun open(fragment: Fragment) = (requireActivity() as MainActivity).push(fragment)

    protected fun swap(fragment: Fragment) = (requireActivity() as MainActivity).replace(fragment)

    protected fun goHome() = (requireActivity() as MainActivity).goHome()

    protected fun back() {
        val activity = requireActivity()
        if ((activity as MainActivity).canGoBack()) activity.supportFragmentManager.popBackStack()
        else activity.finish()
    }

    protected fun header(
        title: CharSequence,
        subtitle: CharSequence? = null,
        showBack: Boolean = true,
        timer: Boolean = false,
        favorite: Boolean = false
    ) {
        val view = requireView()
        view.findViewById<TextView>(R.id.txtTitle).text = title

        val sub = view.findViewById<TextView>(R.id.txtSubtitle)
        if (subtitle.isNullOrBlank()) {
            sub.visibility = View.GONE
        } else {
            sub.visibility = View.VISIBLE
            sub.text = subtitle
        }

        val btnBack = view.findViewById<ImageButton>(R.id.btnBack)
        btnBack.visibility = if (showBack) View.VISIBLE else View.GONE
        btnBack.setOnClickListener { back() }

        view.findViewById<ImageButton>(R.id.btnAction).visibility =
            if (favorite) View.VISIBLE else View.GONE
        view.findViewById<TextView>(R.id.txtTimer).visibility =
            if (timer) View.VISIBLE else View.GONE
    }

    protected fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    protected fun formatNumber(value: Int): String =
        String.format(java.util.Locale("tr", "TR"), "%,d", value)
}
