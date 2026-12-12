package com.hamzaozcan.aol.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BankParserTest {

    private val sampleJson = """
    {
      "meta": {
        "source": "MEB AÖL",
        "totals": { "questions": 3, "courses": 2 },
        "terms": [
          { "id": "2022-2", "label": "2022 2. Dönem", "short": "22·2" },
          { "id": "2022-3", "label": "2022 3. Dönem", "short": "22·3" }
        ]
      },
      "courses": [
        {
          "id": "mat",
          "name": "Temel Matematik",
          "category": "Sayısal",
          "level": 10,
          "selective": false,
          "terms": ["2022-2", "2022-3"],
          "questionCount": 2,
          "usableCount": 1
        },
        {
          "id": "tar",
          "name": "Tarih",
          "category": "Sözel",
          "level": null,
          "terms": ["2022-3"],
          "questionCount": 1,
          "usableCount": 1
        }
      ],
      "questions": [
        {
          "id": "mat-1",
          "courseId": "mat",
          "term": "2022-2",
          "number": 1,
          "stem": "2+2 kaçtır?",
          "options": ["3", "4", "5", "6"],
          "answer": 1,
          "usable": true
        },
        {
          "id": "mat-2",
          "courseId": "mat",
          "term": "2022-3",
          "number": 2,
          "stem": "Boş soru",
          "options": ["A", "B", "C", "D"],
          "answer": 0,
          "usable": false
        },
        {
          "id": "tar-1",
          "courseId": "tar",
          "term": "2022-3",
          "number": 1,
          "stem": "Kullanılabilirlik alanı olmayan soru",
          "options": ["A", "B", "C", "D"],
          "answer": 2
        }
      ]
    }
    """.trimIndent()

    @Test
    fun `meta alanları çözümlenir`() {
        val bank = BankParser.parse(sampleJson)

        assertEquals("MEB AÖL", bank.meta.source)
        assertEquals(3, bank.meta.totalQuestions)
        assertEquals(2, bank.meta.totalCourses)
        assertEquals(2, bank.meta.terms.size)
        assertEquals("22·2", bank.meta.terms[0].short)
    }

    @Test
    fun `dersler varsayılan değerlerle çözümlenir`() {
        val bank = BankParser.parse(sampleJson)

        val math = bank.courses.first { it.id == "mat" }
        assertEquals("Temel Matematik", math.name)
        assertEquals(10, math.level)
        assertFalse(math.selective)
        assertEquals(listOf("2022-2", "2022-3"), math.terms)
        assertEquals(1, math.usableCount)

        val history = bank.courses.first { it.id == "tar" }
        // "level": null -> 0, "selective" yok -> false
        assertEquals(0, history.level)
        assertFalse(history.selective)
    }

    @Test
    fun `sorular ve kullanılabilirlik işaretleri çözümlenir`() {
        val bank = BankParser.parse(sampleJson)

        assertEquals(3, bank.questions.size)

        val first = bank.questions[0]
        assertEquals("mat-1", first.id)
        assertEquals(1, first.answer)
        assertEquals("B", first.correctLetter)
        assertEquals(4, first.options.size)
        assertTrue(first.usable)

        // "usable" alanı yok -> varsayılan true
        assertTrue(bank.questions[2].usable)
        assertFalse(bank.questions[1].usable)
    }

    @Test
    fun `Repo indeksleri doğru kurulur`() {
        // JVM'de taze bir test çalıştırmasında Repo henüz yüklenmemiştir.
        val bank = BankParser.parse(sampleJson)
        Repo.apply(bank)

        assertEquals(3, Repo.totalQuestions)
        assertEquals(2, Repo.courses.size)
        assertEquals(1, Repo.usableQuestions("mat").size)
        assertEquals(2, Repo.questionsByCourse["mat"]?.size)
        assertEquals("Temel Matematik", Repo.question("mat-1")?.let { Repo.course(it.courseId)?.name })
        assertEquals("22·3", Repo.termName("2022-3"))
        // Bilinmeyen dönem kimliği olduğu gibi döner
        assertEquals("2099-9", Repo.termName("2099-9"))
    }
}
