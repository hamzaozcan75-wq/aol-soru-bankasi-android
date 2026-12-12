package com.hamzaozcan.aol

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.hamzaozcan.aol.data.Repo
import com.hamzaozcan.aol.data.Store
import com.hamzaozcan.aol.ui.HomeFragment

class MainActivity : AppCompatActivity() {

    lateinit var store: Store
        private set

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        store = Store(this)

        if (savedInstanceState != null) {
            // Süreç öldürülüp geri yüklendiyse fragment'lar Repo'ya erişmeden
            // önce veriyi hazırlamak gerekir; bu yüzden senkron yüklüyoruz.
            if (!Repo.loaded) {
                try {
                    Repo.load(applicationContext)
                } catch (t: Throwable) {
                    android.widget.Toast.makeText(
                        this,
                        "Soru bankası yüklenemedi: ${t.message}",
                        android.widget.Toast.LENGTH_LONG
                    ).show()
                }
            }
            findViewById<View>(R.id.loading).visibility = View.GONE
            return
        }

        Thread {
            var error: Throwable? = null
            try {
                Repo.load(applicationContext)
            } catch (t: Throwable) {
                error = t
            }
            runOnUiThread {
                findViewById<View>(R.id.loading).visibility = View.GONE
                if (error != null) {
                    android.widget.Toast.makeText(
                        this,
                        "Soru bankası yüklenemedi: ${error.message}",
                        android.widget.Toast.LENGTH_LONG
                    ).show()
                }
                supportFragmentManager.beginTransaction()
                    .replace(R.id.container, HomeFragment())
                    .commitAllowingStateLoss()
            }
        }.start()
    }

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

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (canGoBack()) {
            super.onBackPressed()
        } else {
            finish()
        }
    }
}
