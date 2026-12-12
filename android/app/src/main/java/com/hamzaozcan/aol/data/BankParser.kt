package com.hamzaozcan.aol.data

import org.json.JSONObject

/** questions.json içeriğinin çözümlenmiş hâli. */
class ParsedBank(
    val meta: Meta,
    val courses: List<Course>,
    val questions: List<Question>
)

/**
 * questions.json içeriğini veri modellerine dönüştürür.
 * Android sınıflarına bağımlı değildir; bu sayede saf JVM birim testleriyle doğrulanabilir.
 */
object BankParser {

    fun parse(json: String): ParsedBank {
        val root = JSONObject(json)
        val metaJson = root.getJSONObject("meta")
        val totals = metaJson.getJSONObject("totals")

        val terms = ArrayList<TermInfo>()
        val termNames = HashMap<String, String>()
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

        val meta = Meta(
            source = metaJson.getString("source"),
            totalQuestions = totals.getInt("questions"),
            totalCourses = totals.getInt("courses"),
            terms = terms
        )

        val courses = ArrayList<Course>()
        val courseArray = root.getJSONArray("courses")
        for (i in 0 until courseArray.length()) {
            val item = courseArray.getJSONObject(i)
            val termList = ArrayList<String>()
            val termsJson = item.getJSONArray("terms")
            for (t in 0 until termsJson.length()) termList.add(termsJson.getString(t))

            courses.add(
                Course(
                    id = item.getString("id"),
                    name = item.getString("name"),
                    category = item.getString("category"),
                    level = if (item.isNull("level")) 0 else item.getInt("level"),
                    selective = item.optBoolean("selective", false),
                    terms = termList,
                    questionCount = item.optInt("questionCount", 0),
                    usableCount = item.optInt("usableCount", 0)
                )
            )
        }

        val questions = ArrayList<Question>()
        val questionArray = root.getJSONArray("questions")
        for (i in 0 until questionArray.length()) {
            val item = questionArray.getJSONObject(i)
            val optionsJson = item.getJSONArray("options")
            val options = ArrayList<String>(4)
            for (o in 0 until optionsJson.length()) options.add(optionsJson.getString(o))

            questions.add(
                Question(
                    id = item.getString("id"),
                    courseId = item.getString("courseId"),
                    term = item.getString("term"),
                    number = item.getInt("number"),
                    stem = item.getString("stem"),
                    options = options,
                    answer = item.getInt("answer"),
                    usable = item.optBoolean("usable", true)
                )
            )
        }

        return ParsedBank(meta, courses, questions)
    }
}
