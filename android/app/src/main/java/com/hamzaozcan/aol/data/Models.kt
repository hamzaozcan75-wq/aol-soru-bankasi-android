package com.hamzaozcan.aol.data

data class Course(
    val id: String,
    val name: String,
    val category: String,
    val level: Int,
    val selective: Boolean,
    val terms: List<String>,
    val questionCount: Int,
    val usableCount: Int
)

data class Question(
    val id: String,
    val courseId: String,
    val term: String,
    val number: Int,
    val stem: String,
    val options: List<String>,
    val answer: Int,
    val usable: Boolean
) {
    val correctLetter: String
        get() = ('A' + answer).toString()
}

data class TermInfo(
    val id: String,
    val label: String,
    val short: String
)

data class Meta(
    val source: String,
    val totalQuestions: Int,
    val totalCourses: Int,
    val terms: List<TermInfo>
)
