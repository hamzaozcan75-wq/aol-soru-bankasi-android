package com.hamzaozcan.aol.data

import android.content.Context

/**
 * assets/questions.json dosyasını belleğe yükler ve ders/soru sorgularını sağlar.
 * Veri küçük olduğu için (yaklaşık 1,5 MB) tek seferlik yükleme yeterlidir.
 * JSON çözümlemesi [BankParser]'a devredilmiştir; böylece yükleme mantığı test edilebilir kalır.
 */
object Repo {

    @Volatile
    var loaded = false
        private set

    lateinit var meta: Meta
        private set

    val courses = LinkedHashMap<String, Course>()
    val questionsByCourse = HashMap<String, MutableList<Question>>()
    val usableByCourse = HashMap<String, MutableList<Question>>()
    val byId = HashMap<String, Question>()
    private val termNames = HashMap<String, String>()

    var totalQuestions = 0
        private set

    @Synchronized
    fun load(context: Context) {
        if (loaded) return

        val json = context.assets.open("questions.json").bufferedReader().use { it.readText() }
        apply(BankParser.parse(json))
    }

    /** Çözümlenmiş bankayı indekslere işler; [load] ve birim testleri tarafından kullanılır. */
    @Synchronized
    fun apply(bank: ParsedBank) {
        if (loaded) return

        meta = bank.meta
        for (term in bank.meta.terms) termNames[term.id] = term.short

        for (course in bank.courses) {
            courses[course.id] = course
            questionsByCourse[course.id] = ArrayList()
            usableByCourse[course.id] = ArrayList()
        }

        for (question in bank.questions) {
            questionsByCourse[question.courseId]?.add(question)
            if (question.usable) usableByCourse[question.courseId]?.add(question)
            byId[question.id] = question
            totalQuestions++
        }

        loaded = true
    }

    fun course(id: String?): Course? = id?.let { courses[it] }

    fun question(id: String?): Question? = id?.let { byId[it] }

    fun termName(id: String): String = termNames[id] ?: id

    fun usableQuestions(courseId: String): List<Question> =
        usableByCourse[courseId] ?: emptyList()

    fun pool(courseIds: Collection<String>, usableOnly: Boolean = true): List<Question> {
        val result = ArrayList<Question>()
        for (id in courseIds) {
            val source = if (usableOnly) usableByCourse[id] else questionsByCourse[id]
            if (source != null) result.addAll(source)
        }
        return result
    }

    fun selectedCourses(ids: Collection<String>): List<Course> =
        ids.mapNotNull { courses[it] }.sortedWith(compareBy({ it.category }, { it.name }))
}
