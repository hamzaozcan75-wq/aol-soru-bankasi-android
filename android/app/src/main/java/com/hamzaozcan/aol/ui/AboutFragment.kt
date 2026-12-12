package com.hamzaozcan.aol.ui

import android.os.Bundle
import android.view.View
import android.widget.TextView
import com.hamzaozcan.aol.R
import com.hamzaozcan.aol.data.Repo

class AboutFragment : BaseFragment(R.layout.fragment_about) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        header("Hakkında", "Kaynak ve kapsam", showBack = true)

        val meta = Repo.meta
        view.findViewById<TextView>(R.id.txtAboutSource).text =
            "${meta.source} tarafından yayımlanan çıkmış sınav soruları (aokyurtdisi.meb.gov.tr). " +
                "2021-2022 eğitim öğretim yılı 2. ve 3. dönem kitapçıkları."

        view.findViewById<TextView>(R.id.txtAboutScope).text =
            "${meta.totalCourses} ders, ${meta.terms.size} dönem, " +
                "${formatNumber(meta.totalQuestions)} soru. Dersler zorunlu/seçmeli olarak ayrılmaz; " +
                "hangi derslere çalışacağını sen seçersin."
    }
}
