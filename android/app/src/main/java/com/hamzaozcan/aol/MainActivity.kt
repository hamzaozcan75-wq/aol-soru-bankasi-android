package com.hamzaozcan.aol

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.lifecycleScope
import com.hamzaozcan.aol.data.Repo
import com.hamzaozcan.aol.data.Store
import com.hamzaozcan.aol.databinding.ActivityMainBinding
import com.hamzaozcan.aol.ui.HomeFragment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    lateinit var store: Store
        private set

    /** Fragment yığını boşken devre dışı kalır; sistemin varsayılan davranışı (uygulamayı kapat) işler. */
    private lateinit var backCallback: OnBackPressedCallback

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        store = Store(this)

        backCallback = object : OnBackPressedCallback(false) {
            override fun handleOnBackPressed() {
                supportFragmentManager.popBackStack()
            }
        }
        onBackPressedDispatcher.addCallback(this, backCallback)
        supportFragmentManager.addOnBackStackChangedListener {
            backCallback.isEnabled = supportFragmentManager.backStackEntryCount > 0
        }

        if (savedInstanceState != null) {
            // Süreç öldürülüp geri yüklendiyse fragment'lar Repo'ya erişmeden
            // önce veriyi hazırlamak gerekir; bu yüzden senkron yüklüyoruz.
            if (!Repo.loaded) {
                try {
                    Repo.load(applicationContext)
                } catch (t: Throwable) {
                    Toast.makeText(this, loadErrorMessage(t), Toast.LENGTH_LONG).show()
                }
            }
            binding.loading.visibility = View.GONE
            return
        }

        // JSON yükleme arka planda; sonuç ana iş parçacığında değerlendirilir.
        lifecycleScope.launch {
            val error = runCatching {
                withContext(Dispatchers.IO) { Repo.load(applicationContext) }
            }.exceptionOrNull()

            binding.loading.visibility = View.GONE
            if (error != null) {
                Toast.makeText(this@MainActivity, loadErrorMessage(error), Toast.LENGTH_LONG).show()
                return@launch
            }
            supportFragmentManager.beginTransaction()
                .replace(R.id.container, HomeFragment())
                .commitAllowingStateLoss()
        }
    }

    private fun loadErrorMessage(t: Throwable): String =
        "Soru bankası yüklenemedi: ${t.message ?: t.javaClass.simpleName}"

    /** Yeni ekranı yığına ekler; geri tuşu önceki ekrana döner. */
    fun push(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(
                android.R.anim.fade_in, android.R.anim.fade_out,
                android.R.anim.fade_in, android.R.anim.fade_out
            )
            .replace(R.id.container, fragment)
            .addToBackStack(null)
            .commit()
    }

    /** Aynı ekranı yığına eklemeden değiştirir (ör. soru -> sonuç). */
    fun replace(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
            .replace(R.id.container, fragment)
            .commit()
    }

    fun goHome() {
        supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
    }

    fun canGoBack(): Boolean = supportFragmentManager.backStackEntryCount > 0
}
