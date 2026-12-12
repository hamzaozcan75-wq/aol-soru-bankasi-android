"""Soru bankası doğrulama betiği.

Kullanım:
    py scripts/validate_bank.py
    py scripts/validate_bank.py data/exams/questions_2021_2022.json
"""

import io
import json
import os
import sys
from collections import Counter

BASE_DIR = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DEFAULT = os.path.join(BASE_DIR, "data", "exams", "questions_2021_2022.json")
LETTERS = "ABCD"
# UTF-8'in yanlış kod sayfasıyla çözülmesinden kalan tipik bozulma izleri.
MOJIBAKE = (
    "\u00c3\u00bc",
    "\u00c3\u00b6",
    "\u00c3\u00a7",
    "\u00c3\u2013",
    "\u00c3\u0153",
    "\u00c3\u2021",
    "\u00c4\u00b1",
    "\u00c4\u0178",
    "\u00c5\u0178",
    "\u00c4\u00b0",
    "\u00c5\u017e",
    "\u00e2\u20ac",
    "\ufffd",  # değiştirme karakteri
)


def has_mojibake(text):
    return any(token in text for token in MOJIBAKE)


def main():
    path = sys.argv[1] if len(sys.argv) > 1 else DEFAULT
    with io.open(path, encoding="utf-8") as handle:
        bank = json.load(handle)

    errors = []

    meta = bank.get("meta", {})
    courses = bank.get("courses", [])
    questions = bank.get("questions", [])
    totals = meta.get("totals", {})

    course_ids = {course["id"] for course in courses}
    if len(course_ids) != len(courses):
        errors.append("Ders kimlikleri benzersiz değil.")

    for course in courses:
        if has_mojibake(course.get("name", "")):
            errors.append(f"{course['id']}: ders adında karakter bozulması")

    if totals.get("courses") != len(courses):
        errors.append(f"meta.courses={totals.get('courses')} != {len(courses)}")
    if totals.get("questions") != len(questions):
        errors.append(f"meta.questions={totals.get('questions')} != {len(questions)}")

    usable = 0
    answers = Counter()
    ids = set()
    per_course = Counter()

    for question in questions:
        qid = question.get("id")
        if qid in ids:
            errors.append(f"Tekrarlanan soru kimliği: {qid}")
        ids.add(qid)

        if question.get("courseId") not in course_ids:
            errors.append(f"{qid}: bilinmeyen ders {question.get('courseId')}")

        options = question.get("options", [])
        answer = question.get("answer", -1)
        if len(options) != 4:
            errors.append(f"{qid}: seçenek sayısı {len(options)}")
        if not 0 <= answer <= 3:
            errors.append(f"{qid}: cevap indeksi {answer}")

        text = " ".join([str(question.get("stem", ""))] + [str(option) for option in options])
        if has_mojibake(text):
            errors.append(f"{qid}: soru metninde karakter bozulması")

        if question.get("usable"):
            usable += 1
            answers[LETTERS[answer]] += 1
            per_course[question["courseId"]] += 1
            if not options or any(not str(option).strip() for option in options):
                errors.append(f"{qid}: kullanılabilir ama boş seçenek var")
            if not str(question.get("stem", "")).strip():
                errors.append(f"{qid}: kullanılabilir ama soru kökü boş")

    for course in courses:
        expected = per_course.get(course["id"], 0)
        if course.get("usableCount") != expected:
            errors.append(
                f"{course['id']}: usableCount={course.get('usableCount')} != {expected}"
            )

    print(f"Dosya       : {path}")
    print(f"Ders        : {len(courses)}")
    print(f"Soru        : {len(questions)}")
    print(f"Kullanılabilir: {usable} (%{usable * 100.0 / max(len(questions), 1):.1f})")
    print(f"Cevap dağılımı: " + ", ".join(f"{k}={answers[k]}" for k in LETTERS))

    if errors:
        print(f"\nHATA ({len(errors)}):")
        for error in errors[:50]:
            print(f"  - {error}")
        if len(errors) > 50:
            print(f"  ... ve {len(errors) - 50} hata daha")
        return 1

    print("\nTüm kontroller geçti.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
