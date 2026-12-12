package com.hamzaozcan.aol.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.viewbinding.ViewBinding
import com.hamzaozcan.aol.MainActivity
import com.hamzaozcan.aol.R
import com.hamzaozcan.aol.data.Store
import java.util.Locale

/**
 * Tüm ekranların ortak temeli. ViewBinding ile tip güvenli view erişimi sağlar;
 * binding, görünüm yok edildiğinde sıfırlanır (bellek sızıntısı önlenir).
 */
abstract class BaseFragment<VB : ViewBinding>(
    private val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> VB
) : Fragment() {

    private var _binding: VB? = null

    /** Görünüm var olduğu sürece geçerli; onDestroyView sonrası erişim hataya düşer. */
    protected val binding: VB
        get() = _binding ?: throw IllegalStateException(
            "${this::class.java.simpleName} için binding yalnızca onViewCreated ile onDestroyView arasındadır."
        )

    /** header() gibi ortak erişimler için kök görünüm. */
    protected val rootView: View get() = binding.root

    protected val store: Store
        get() = (requireActivity() as MainActivity).store

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = bindingInflater(inflater, container, false)
        return binding.root
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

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
        binding.root.findViewById<TextView>(R.id.txtTitle).text = title

        val sub = binding.root.findViewById<TextView>(R.id.txtSubtitle)
        if (subtitle.isNullOrBlank()) {
            sub.visibility = View.GONE
        } else {
            sub.visibility = View.VISIBLE
            sub.text = subtitle
        }

        val btnBack = binding.root.findViewById<ImageButton>(R.id.btnBack)
        btnBack.visibility = if (showBack) View.VISIBLE else View.GONE
        btnBack.setOnClickListener { back() }

        binding.root.findViewById<ImageButton>(R.id.btnAction).visibility =
            if (favorite) View.VISIBLE else View.GONE
        binding.root.findViewById<TextView>(R.id.txtTimer).visibility =
            if (timer) View.VISIBLE else View.GONE
    }

    protected fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    protected fun formatNumber(value: Int): String =
        String.format(Locale("tr", "TR"), "%,d", value)
}
