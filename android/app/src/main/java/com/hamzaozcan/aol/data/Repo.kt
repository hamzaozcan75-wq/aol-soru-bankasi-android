package com.hamzaozcan.aol.data

import android.content.Context
import org.json.JSONObject

/**
 * assets/questions.json dosyasını belleğe yükler ve ders/soru sorgularını sağlar.
 * Veri küçük olduğu için (yaklaşık 1,5 MB) tek seferlik yükleme yeterlidir.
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
        val root = JSONObject(json)
        val metaJson = root.getJSONObject("meta")
        val totals = metaJson.getJSONObject("totals")

        val terms = ArrayList<TermInfo>()
        val termArray = metaJson.getJSONArray("terms")
        for (i in 0 until termArray.length()) {
            val item = termArray.getJSONObject(i)
            val info = TermInfo(
                id = item.getString("id"),
                label = item.getString("label"),
                short = item.getString("short")
            )
            terms.add(info)
            termNames[info.id] = info.short
        }

        meta = Meta(
            source = metaJson.getString("source"),
            totalQuestions = totals.getInt("questions"),
            totalCourses = totals.getInt("courses"),
            terms = terms
        )

        val courseArray = root.getJSONArray("courses")
        for (i in 0 until courseArray.length()) {
            val item = courseArray.getJSONObject(i)
            val termList = ArrayList<String>()
            val termsJson = item.getJSONArray("terms")
            for (t in 0 until termsJson.length()) termList.add(termsJson.getString(t))

            val course = Course(
                id = item.getString("id"),
                name = item.getString("name"),
                category = item.getString("category"),
                level = if (item.isNull("level")) 0 else item.getInt("level"),
                selective = item.optBoolean("selective", false),
                terms = termList,
                questionCount = item.optInt("questionCount", 0),
                usableCount = item.optInt("usableCount", 0)
            )
            courses[course.id] = course
            questionsByCourse[course.id] = ArrayList()
            usableByCourse[course.id] = ArrayList()
        }

        val questionArray = root.getJSONArray("questions")
        for (i in 0 until questionArray.length()) {
            val item = questionArray.getJSONObject(i)
            val optionsJson = item.getJSONArray("options")
            val options = ArrayList<String>(4)
            for (o in 0 until optionsJson.length()) options.add(optionsJson.getString(o))

            val question = Question(
                id = item.getString("id"),
                courseId = item.getString("courseId"),
                term = item.getString("term"),
                number = item.getInt("number"),
                stem = item.getString("stem"),
                options = options,
                answer = item.getInt("answer"),
                usable = item.optBoolean("usable", true)
            )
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
