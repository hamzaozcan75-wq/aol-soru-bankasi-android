#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
AÖL çıkmış sınav sorularını (2021-2022 / Batı Avrupa Programı) PDF
kitapçıklarından çıkarıp yapılandırılmış JSON üretir.

Kaynak: https://aokyurtdisi.meb.gov.tr/www/bati-avrupa-programi-cikmis-sinav-sorulari/icerik/3
MEB, 2021-2022 eğitim öğretim yılının 2. ve 3. dönem kitapçıklarını bu sayfada
ZIP arşivi olarak yayımlıyor. Her PDF tek bir dersin 20 sorusunu ve cevap
anahtarını içeriyor.

Kullanım:
    py scripts/extract_exams.py            # indir + çıkar
    py scripts/extract_exams.py --no-download
"""

import argparse
import io
import json
import os
import re
import sys
import zipfile
from datetime import datetime

BASE_DIR = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RAW_DIR = os.path.join(BASE_DIR, "data", "raw", "exams")
EXAMS_DIR = os.path.join(BASE_DIR, "data", "exams")
ASSETS_DIR = os.path.join(BASE_DIR, "android", "app", "src", "main", "assets")

SOURCE_PAGE = "https://aokyurtdisi.meb.gov.tr/www/bati-avrupa-programi-cikmis-sinav-sorulari/icerik/3"
SOURCE_NAME = "MEB Açık Öğretim Lisesi - Batı Avrupa Programı"

TERMS = [
    {
        "id": "2021-2022-2",
        "label": "2021-2022 · 2. Dönem",
        "short": "2022 II. Dönem",
        "period": "2021-2022",
        "term": 2,
        "year": 2022,
        "exam_note": "Nisan 2022",
        "zips": [
            "https://aokyurtdisi.meb.gov.tr/meb_iys_dosyalar/2022_04/14115152_112-154.zip",
            "https://aokyurtdisi.meb.gov.tr/meb_iys_dosyalar/2022_04/14115220_163-541.zip",
            "https://aokyurtdisi.meb.gov.tr/meb_iys_dosyalar/2022_04/14115255_542-836.zip",
            "https://aokyurtdisi.meb.gov.tr/meb_iys_dosyalar/2022_04/14115339_998-40974.zip",
        ],
    },
    {
        "id": "2021-2022-3",
        "label": "2021-2022 · 3. Dönem",
        "short": "2022 III. Dönem",
        "period": "2021-2022",
        "term": 3,
        "year": 2022,
        "exam_note": "Temmuz 2022",
        "zips": [
            "https://aokyurtdisi.meb.gov.tr/meb_iys_dosyalar/2022_07/04160605_111-154_A.zip",
            "https://aokyurtdisi.meb.gov.tr/meb_iys_dosyalar/2022_07/04160620_163-546_A.zip",
            "https://aokyurtdisi.meb.gov.tr/meb_iys_dosyalar/2022_07/04160630_547-999.zip",
            "https://aokyurtdisi.meb.gov.tr/meb_iys_dosyalar/2022_07/04160638_40135-40974.zip",
        ],
    },
]

FOOTER_RE = re.compile(r"^\d{4}\s+AÖO-AÖL.*$", re.I)
NUM_RE = re.compile(r"^(\d{1,2})\.$")
LABELS = ("A)", "B)", "C)", "D)")

# Ders adından ana kategori üretmek için kural listesi (sıra önemli)
CATEGORY_RULES = [
    ("DİN KÜLTÜRÜ", "Din Kültürü"),
    ("TEMEL DİNİ", "Din Kültürü"),
    ("PEYGAMBER", "Din Kültürü"),
    ("SANAT TARIHI", "Sanat"),
    ("FELSEFE", "Felsefe Grubu"),
    ("MANTIK", "Felsefe Grubu"),
    ("PSİKOLOJİ", "Felsefe Grubu"),
    ("SOSYOLOJİ", "Felsefe Grubu"),
    ("TARİH", "Tarih"),
    ("İNKILAP", "Tarih"),
    ("COĞRAFYA", "Coğrafya"),
    ("MATEMATİK", "Matematik"),
    ("FİZİK", "Fen Bilimleri"),
    ("KİMYA", "Fen Bilimleri"),
    ("BİYOLOJİ", "Fen Bilimleri"),
    ("TÜRK DİLİ", "Türk Dili ve Edebiyatı"),
    ("SAĞLIK", "Sağlık"),
    ("ALMANCA", "Yabancı Dil"),
    ("İNGİLİZCE", "Yabancı Dil"),
    ("FRANSIZCA", "Yabancı Dil"),
    ("DEMOKRASİ", "Sosyal Bilimler"),
    ("EKONOMİ", "Sosyal Bilimler"),
    ("İŞLETME", "Sosyal Bilimler"),
    ("GİRİŞİMCİLİK", "Sosyal Bilimler"),
    ("SANAT TARİHİ", "Sanat"),
]


def clean_page(text, first_page):
    """PDF sayfasını satırlara ayırır; üstbilgi/altbilgi ve sayfa numarasını atar."""
    lines = [" ".join(line.split()) for line in text.splitlines()]

    while lines and not lines[0]:
        lines.pop(0)
    while lines and not lines[-1]:
        lines.pop()

    lines = [line for line in lines if not FOOTER_RE.match(line)]

    while lines and not lines[-1]:
        lines.pop()
    # Sayfa numarası her sayfanın son satırında tek başına bulunur
    if lines and re.fullmatch(r"\d{1,3}", lines[-1]):
        lines.pop()

    while lines and not lines[0]:
        lines.pop(0)
    # 2. sayfadan itibaren sol üstteki kitapçık grubu harfi (A/B)
    if not first_page and lines and lines[0] in ("A", "B", "C", "D"):
        lines.pop(0)
    return lines


def join_text(lines):
    """Satırları paragraf hâline getirir; madde işaretlerini korur."""
    parts = []
    for line in lines:
        line = line.strip()
        if not line:
            continue
        if parts and re.match(r"^(I|II|III|IV|V|\d{1,2})[\.\)]\s", line):
            parts.append("\n" + line)
        else:
            parts.append(line)
    text = ""
    for part in parts:
        if part.startswith("\n"):
            text += part
        elif text:
            text += " " + part
        else:
            text = part
    return text.strip()


def split_body_and_key(pages, header=None):
    lines = []
    for index, page in enumerate(pages):
        lines.extend(clean_page(page, index == 0))
    if header and lines and lines[0] == header.strip():
        lines.pop(0)
    for index, line in enumerate(lines):
        if "Cevap Anahtarı" in line:
            return lines[:index], lines[index:]
    return lines, []


def parse_questions(lines):
    """Kitapçık gövdesinden soruları çıkarır.

    PDF metin akışı şu sırada geliyor:
        soru kökü / soru numarası / A seçeneği / "A)" / B / "B)" ...
    Bu yüzden her "D)" bir sorunun sonu kabul edilir ve geriye doğru
    numara ile A), B), C) etiketleri aranır.
    """
    d_positions = [i for i, line in enumerate(lines) if line.strip() == "D)"]
    questions = []
    previous_end = 0

    for expected, d_index in enumerate(d_positions, start=1):
        segment = lines[previous_end:d_index]
        previous_end = d_index + 1

        number_index = None
        for i in range(len(segment) - 1, -1, -1):
            match = NUM_RE.match(segment[i].strip())
            if match and int(match.group(1)) == expected:
                number_index = i
                break
        if number_index is None:
            for i in range(len(segment) - 1, -1, -1):
                if NUM_RE.match(segment[i].strip()):
                    number_index = i
                    break
        if number_index is None:
            continue

        stem = join_text(segment[:number_index])
        options = []
        current = []
        for line in segment[number_index + 1:]:
            if line.strip() in ("A)", "B)", "C)"):
                options.append(join_text(current))
                current = []
            else:
                current.append(line)
        options.append(join_text(current))

        if len(options) != 4:
            continue
        questions.append({"number": expected, "stem": stem, "options": options})

    return questions


def parse_answer_key(lines):
    letters = []
    for line in lines:
        if "Grubu" in line or "Cevap" in line:
            continue
        tokens = line.split()
        if tokens and all(re.fullmatch(r"[A-D]", token) for token in tokens):
            letters.extend(tokens)
    return letters


def normalize_course_name(header):
    name = re.sub(r"\s+[A-D]$", "", header.strip())
    return " ".join(name.split())


def normalize_for_match(text):
    """Türkçe büyük/küçük harf farklarını (İ, I, ı) eşitler."""
    return (
        text.replace("İ", "i")
        .replace("I", "i")
        .replace("ı", "i")
        .lower()
    )


def course_category(name):
    haystack = normalize_for_match(name)
    for needle, category in CATEGORY_RULES:
        if normalize_for_match(needle) in haystack:
            return category
    return "Diğer"


def course_level(name):
    match = re.search(r"(\d+)\s*$", name)
    return int(match.group(1)) if match else None


def is_usable(stem, options):
    if not stem or len(stem) < 15:
        return False
    if any(not option.strip() for option in options):
        return False
    # Kök, kaybolmuş bir formülün ortasından başlıyorsa ("işleminin sonucu...")
    if stem[0].islower():
        return False
    if stem.count("  ") > 0:
        return False
    return True


def download_zips(term):
    import requests

    term_dir = os.path.join(RAW_DIR, term["id"])
    os.makedirs(term_dir, exist_ok=True)
    paths = []
    for url in term["zips"]:
        filename = os.path.basename(url)
        path = os.path.join(term_dir, filename)
        if os.path.exists(path) and os.path.getsize(path) > 0:
            paths.append((url, path))
            continue
        print(f"  indiriliyor: {filename}")
        response = requests.get(url, timeout=180)
        response.raise_for_status()
        with open(path, "wb") as handle:
            handle.write(response.content)
        paths.append((url, path))
    return paths


def extract_term(term, zips):
    from pypdf import PdfReader

    questions = []
    courses = {}
    booklet_count = 0
    skipped = []

    for url, path in zips:
        with zipfile.ZipFile(path) as archive:
            for entry in archive.namelist():
                if not entry.lower().endswith(".pdf"):
                    continue
                code_match = re.match(r"(\d+)_[A-D]\.pdf$", os.path.basename(entry))
                if not code_match:
                    skipped.append(f"{term['id']}:{entry}")
                    continue
                code = code_match.group(1)

                reader = PdfReader(io.BytesIO(archive.read(entry)))
                pages = [page.extract_text() or "" for page in reader.pages]
                if not pages:
                    skipped.append(f"{term['id']}:{entry} (boş)")
                    continue

                header = next((line.strip() for line in pages[0].splitlines() if line.strip()), "")
                name = normalize_course_name(header)
                body, key_lines = split_body_and_key(pages, header)
                booklet_questions = parse_questions(body)
                answers = parse_answer_key(key_lines)

                if len(booklet_questions) != 20 or len(answers) != 20:
                    skipped.append(
                        f"{term['id']}:{entry} (soru={len(booklet_questions)}, cevap={len(answers)})"
                    )
                    continue

                booklet_count += 1
                course = courses.setdefault(code, {
                    "id": code,
                    "name": name,
                    "category": course_category(name),
                    "level": course_level(name),
                    "selective": name.upper().startswith("SEÇMELİ"),
                    "terms": [],
                })
                course["terms"].append(term["id"])

                for item, letter in zip(booklet_questions, answers):
                    option_index = ord(letter) - ord("A")
                    stem = item["stem"]
                    options = item["options"]
                    questions.append({
                        "id": f"{term['id']}-{code}-{item['number']}",
                        "courseId": code,
                        "term": term["id"],
                        "number": item["number"],
                        "stem": stem,
                        "options": options,
                        "answer": option_index,
                        "usable": is_usable(stem, options),
                    })

    for course in courses.values():
        course["terms"] = sorted(set(course["terms"]))
        course["questionCount"] = sum(1 for q in questions if q["courseId"] == course["id"])
        course["usableCount"] = sum(
            1 for q in questions if q["courseId"] == course["id"] and q["usable"]
        )

    return questions, courses, booklet_count, skipped


def write_json(path, data, compact=False):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as handle:
        if compact:
            json.dump(data, handle, ensure_ascii=False, separators=(",", ":"))
        else:
            json.dump(data, handle, ensure_ascii=False, indent=2)
    return os.path.getsize(path)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--no-download", action="store_true", help="ZIP'leri indirme, mevcutları kullan")
    args = parser.parse_args()

    all_questions = []
    all_courses = {}
    term_summaries = []
    all_skipped = []

    for term in TERMS:
        print(f"\n[{term['id']}] {term['label']}")
        if args.no_download:
            term_dir = os.path.join(RAW_DIR, term["id"])
            zips = [
                (url, os.path.join(term_dir, os.path.basename(url)))
                for url in term["zips"]
            ]
        else:
            zips = download_zips(term)

        questions, courses, booklet_count, skipped = extract_term(term, zips)
        all_questions.extend(questions)
        all_skipped.extend(skipped)
        for code, course in courses.items():
            if code in all_courses:
                existing = all_courses[code]
                existing["terms"] = sorted(set(existing["terms"]) | set(course["terms"]))
                existing["questionCount"] += course["questionCount"]
                existing["usableCount"] += course["usableCount"]
            else:
                all_courses[code] = course

        usable = sum(1 for q in questions if q["usable"])
        term_summaries.append({
            "id": term["id"],
            "label": term["label"],
            "short": term["short"],
            "period": term["period"],
            "term": term["term"],
            "year": term["year"],
            "examNote": term["exam_note"],
            "sourcePage": SOURCE_PAGE,
            "booklets": booklet_count,
            "courses": len(courses),
            "questions": len(questions),
            "usableQuestions": usable,
        })
        print(f"  kitapçık: {booklet_count}, ders: {len(courses)}, soru: {len(questions)}, kullanılabilir: {usable}")

    courses = sorted(all_courses.values(), key=lambda c: (c["category"], c["name"]))
    usable_total = sum(1 for q in all_questions if q["usable"])

    meta = {
        "generatedAt": datetime.now().isoformat(timespec="seconds"),
        "source": SOURCE_NAME,
        "sourcePage": SOURCE_PAGE,
        "scoring": {
            "questionsPerExam": 20,
            "minutesPerExam": 25,
            "pointsPerQuestion": 5,
            "passScore": 45,
            "wrongAnswerPenalty": False,
        },
        "terms": term_summaries,
        "totals": {
            "courses": len(courses),
            "questions": len(all_questions),
            "usableQuestions": usable_total,
        },
    }

    bank = {"meta": meta, "courses": courses, "questions": all_questions}
    bank_path = os.path.join(EXAMS_DIR, "questions_2021_2022.json")
    size = write_json(bank_path, bank)
    print(f"\nYazıldı: {bank_path} ({size / 1024 / 1024:.2f} MB)")

    # Uygulama varlığı (aynı veri, sıkışık)
    asset_path = os.path.join(ASSETS_DIR, "questions.json")
    asset_size = write_json(asset_path, bank, compact=True)
    print(f"Yazıldı: {asset_path} ({asset_size / 1024 / 1024:.2f} MB)")

    summary = {
        "meta": meta,
        "categories": {},
        "skipped": all_skipped,
    }
    for course in courses:
        summary["categories"].setdefault(course["category"], 0)
        summary["categories"][course["category"]] += course["usableCount"]
    write_json(os.path.join(EXAMS_DIR, "summary.json"), summary)

    if all_skipped:
        print("\nAtlanan kitapçıklar:")
        for item in all_skipped:
            print("  -", item)

    print(f"\nToplam: {len(courses)} ders, {len(all_questions)} soru "
          f"({usable_total} kullanılabilir, %{usable_total / len(all_questions) * 100:.1f})")


if __name__ == "__main__":
    sys.exit(main())
