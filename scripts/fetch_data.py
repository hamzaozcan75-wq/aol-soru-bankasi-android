#!/usr/bin/env python3
"""
AÖL (Açık Öğretim Lisesi) çıkmış soru ve cevaplarını toplu olarak toplu script.
Açık kaynaklardan veri çeker ve proje klasörüne organize eder.
"""

import os
import json
import re
import requests
from bs4 import BeautifulSoup
from datetime import datetime

# Klasör yolları
BASE_DIR = r"D:\Projeler\AOL"
RAW_DIR = os.path.join(BASE_DIR, "data", "raw")
PROCESSED_DIR = os.path.join(BASE_DIR, "data", "processed")
BY_YEAR_DIR = os.path.join(BASE_DIR, "data", "by_year")
BY_COURSE_DIR = os.path.join(BASE_DIR, "data", "by_course")

# AÖL ders kodları ve türleri (zorunlu/seleksiyon)
AOL_COURSE_CODES = {
    "matematik": {"301", "302", "303", "304", "305", "306", "307", "308",
                  "401", "402", "403", "404", "405", "406", "407", "408"},
    "türk_dili": {"101", "102", "103", "104", "105", "106", "107", "108",
                  "201", "202", "203", "204", "205", "206", "207", "208"},
    "fizik": {"101", "102", "103", "104", "105", "105", "106", "107", "108",
              "201", "202", "203", "204", "205", "206", "207", "208"},
    "kimya": {"101", "102", "103", "104", "105", "106", "107", "108",
              "201", "202", "203", "204", "205", "206", "207", "208"},
    "biyoloji": {"101", "102", "103", "104", "105", "106", "107", "108",
                 "201", "202", "203", "204", "205", "206", "207", "208"},
    "coğrafya": {"101", "102", "103", "104", "105", "106", "107", "108",
                 "201", "202", "203", "204", "205", "206", "207", "208"},
    "tarih": {"101", "102", "103", "104", "105", "106", "107", "108",
              "201", "202", "203", "204", "205", "206", "207", "208"},
    "felsefe": {"101", "102", "103", "104", "105", "106", "107", "108",
                "201", "202", "203", "204", "205", "206", "207", "208"},
    "din_kültürü": {"101", "102", "103", "104", "105", "106", "107", "108",
                    "201", "202", "203", "204", "205", "206", "207", "208"},
    "ingilizce": {"101", "102", "103", "104", "105", "106", "107", "108",
                  "201", "202", "203", "204", "205", "206", "207", "208"},
    "almanca": {"101", "102", "103", "104", "105", "106", "107", "108",
                "201", "202", "203", "204", "205", "206", "207", "208"},
    "fransızca": {"101", "102", "103", "104", "105", "106", "107", "108",
                  "201", "202", "203", "204", "205", "206", "207", "208"},
    "müzik": {"101", "102", "103", "104", "105", "106", "107", "108",
              "201", "202", "203", "204", "205", "206", "207", "208"},
}

# Ters harita: kod -> (ders_adı, tip)
CODE_TO_COURSE = {}
for course_name, codes in AOL_COURSE_CODES.items():
    for code in codes:
        CODE_TO_COURSE[code] = (course_name, "zorunlu" if course_name not in ["türk_dili", "ingilizce", "almanca", "fransızca", "müzik"] else "secmeli")


def fetch_aciklise_archive():
    """aciklise.net'ten AÖL çıkmış soru arşivini çeker."""
    print("aciklise.net'ten veri çekiliyor...")
    url = "https://www.aciklise.net/genel/acik-lise-soru-arsivi.html"
    
    try:
        response = requests.get(url, timeout=30)
        response.raise_for_status()
    except requests.RequestException as e:
        print(f"aciklise.net sayfasi alinamadi: {e}")
        return []
    
    soup = BeautifulSoup(response.content, "html.parser")
    questions = []
    
    # Tabloyu bul
    table = soup.find("table")
    if not table:
        print("Tablo bulunamadi, sayfa yapisi degismis olabilir")
        return []
    
    rows = table.find_all("tr")[1:]  # Baslik satirini atla
    
    for row in rows:
        cols = row.find_all("td")
        if len(cols) < 3:
            continue
        
        date_str = cols[0].get_text(strip=True)
        description = cols[1].get_text(strip=True)
        links = cols[2].find_all("a")
        
        # Tarih parse etme
        year_match = re.search(r"(\d{4})", date_str)
        year = year_match.group(1) if year_match else "bilgi_yok"
        
        # Açıklamada 3 haneli kodu ara
        course_code = None
        course_name = "bilgi_yok"
        course_type = "bilgi_yok"
        
        code_match = re.search(r"(\d{3})", description)
        if code_match:
            potential_code = code_match.group(1)
            if potential_code in CODE_TO_COURSE:
                course_name, course_type = CODE_TO_COURSE[potential_code]
                course_code = potential_code
        
        # Google Drive linklerini topla
        link_urls = []
        for link in links:
            href = link.get("href", "")
            if href:
                link_urls.append(href)
        
        questions.append({
            "tarih": date_str,
            "yil": year,
            "aciklama": description,
            "kod": course_code,
            "ders": course_name,
            "tip": course_type,  # zorunlu/seleksiyon
            "linkler": link_urls,
            "kaynak": "aciklise.net"
        })
    
    print(f"{len(questions)} kayit aciklise.net'ten çekildi")
    return questions


def extract_year_from_url(href):
    """URL'den yıl bilgisini çıkar."""
    if not href:
        return "bilgi_yok"
    # URL'den yil çıkar (.../2026_04/ ... formatinda)
    y_match = re.search(r"/(\d{4})_", href)
    if y_match:
        return y_match.group(1)
    # Alternatif: href'in içinde 20xx bul
    y_match2 = re.search(r"20\d{2}", href)
    if y_match2:
        return y_match2.group(0)
    return "bilgi_yok"


def extract_course_from_url(href):
    """URL'den ders kodunu ve tipini çıkar."""
    if not href:
        return None, "bilgi_yok", "bilgi_yok"
    
    # Google Drive URLsinden dosya ismini al
    # Örn: .../69ccb41c32d7c154485255_14mart_aol_1oturum.pdf
    # PDF ismindeki kodları ara
    filename = os.path.basename(href)
    
    # 3 haneli kodu PDF isminde ara (varsayılan format)
    code_match = re.search(r"(\d{3})(?![-\d])", filename)
    if code_match:
        potential_code = code_match.group(1)
        if potential_code in CODE_TO_COURSE:
            course_name, course_type = CODE_TO_COURSE[potential_code]
            return potential_code, course_name, course_type
    
    # URL yolundan yil ve tablo bilgisi çıkar
    # .../2026_04/69ccb41c32d7c154485255_14mart_aol_1oturum.pdf
    y_match = re.search(r"/(\d{4})_", href)
    year = y_match.group(1) if y_match else "bilgi_yok"
    
    return None, "bilgi_yok", "bilgi_yok"


def fetch_aol_meb_archive():
    """aol.meb.gov.tr'ten çıkmış sınav soru arşivini çeker."""
    print("aol.meb.gov.tr'ten veri çekiliyor...")
    questions = []
    url = "https://aol.meb.gov.tr/www/cikmis-sinav-sorulari/icerik/15"
    
    try:
        response = requests.get(url, timeout=30)
        if response.status_code != 200:
            print("Sayfaya ulanamadi")
            return questions
        soup = BeautifulSoup(response.content, "html.parser")
        tables = soup.find_all("table")
        
        # Tüm tabloları tara - her tablodan tarih ve link çıkar
        for table in tables:
            # Tablodaki tüm linkleri al
            links = table.find_all("a")
            
            for link in links:
                href = link.get("href", "")
                if not href:
                    continue
                
                # Link metninden bilgi çıkar
                link_text = link.get_text(strip=True)
                
                # URL'den yil ve ders bilgisi çıkar
                url_year = extract_year_from_url(href)
                url_code, url_course_name, url_course_type = extract_course_from_url(href)
                
                # Google Drive linklerini düzelt
                if "drive.google.com" in href:
                    file_id = re.search(r"[?=id]([a-zA-Z0-9_-]+)", href)
                    if file_id:
                        href = f"https://drive.google.com/uc?id={file_id.group(1)}"
                
                # En iyi tahmini kullan: URL'den yil, varsayılan link metni
                year = url_year if url_year != "bilgi_yok" else "bilgi_yok"
                
                questions.append({
                    "tarih": link_text,
                    "yil": year,
                    "aciklama": link_text,
                    "kod": url_code,
                    "ders": url_course_name,
                    "tip": url_course_type,  # zorunlu/seleksiyon
                    "linkler": [href],
                    "kaynak": "aol.meb.gov.tr"
                })
        
        print(f"{len(questions)} kayit aol.meb.gov.tr'ten çekildi")
        return questions
    except requests.RequestException as e:
        print(f"aol.meb.gov.tr sayfasi alinamadi: {e}")
        return questions


def fetch_aolsoru_archive():
    """aolsoru.com'ten AÖL çıkmış soru arşivini çeker."""
    print("aolsoru.com'ten veri çekiliyor...")
    questions = []
    
    # Popüler sayfaları tara
    course_pages = [
        "https://aolsoru.com/aol-dersleri",
    ]
    
    for course_page in course_pages:
        try:
            response = requests.get(course_page, timeout=30)
            if response.status_code != 200:
                continue
            soup = BeautifulSoup(response.content, "html.parser")
            
            # Linkleri bul
            links = soup.find_all("a", href=True)
            
            for link in links:
                href = link["href"]
                text = link.get_text(strip=True)
                
                # Sadece ilgili linkleri al
                if any(domain in href for domain in ["drive.google.com", "aol.meb.gov.tr", "cdn.eba.gov.tr"]):
                    # URL'den yil çıkar
                    url_year = extract_year_from_url(href)
                    year = url_year if url_year != "bilgi_yok" else "bilgi_yok"
                    
                    # URL'den ders kodu çıkar (PDF isminde)
                    url_code, url_course_name, url_course_type = extract_course_from_url(href)
                    
                    questions.append({
                        "tarih": text,
                        "yil": year,
                        "aciklama": text,
                        "kod": url_code,
                        "ders": url_course_name,
                        "tip": url_course_type,
                        "linkler": [href],
                        "kaynak": "aolsoru.com"
                    })
        except Exception as e:
            print(f"  {course_page} alinamadi: {e}")
            continue
    
    print(f"{len(questions)} kayit aolsoru.com'ten çekildi")
    return questions


def save_question_data(all_questions):
    """Çekilen soru verisini dosyaya kaydeder."""
    timestamp = datetime.now().strftime("%Y%m%d_%H%M%S")
    filename = os.path.join(PROCESSED_DIR, f"questions_{timestamp}.json")
    
    with open(filename, "w", encoding="utf-8") as f:
        json.dump(all_questions, f, ensure_ascii=False, indent=2)
    
    print(f"Veri kaydedildi: {filename}")
    return filename


def organize_by_year(questions):
    """Soruları yılına göre sınıflandırır."""
    organized = {}
    
    for q in questions:
        year = q.get("yil", "bilgi_yok")
        if year not in organized:
            organized[year] = []
        organized[year].append(q)
    
    # Sıralama (en eski yenisi)
    sorted_years = sorted(organized.keys(), key=lambda x: int(re.search(r"\d+", str(x)).group()) if re.search(r"\d+", str(x)) else 9999)
    
    for year in sorted_years:
        year_dir = os.path.join(BY_YEAR_DIR, str(year))
        os.makedirs(year_dir, exist_ok=True)
        
        for q in organized[year]:
            filename = f"{year}_{hash(q.get('aciklama', '')) % 10000}.json"
            filepath = os.path.join(year_dir, filename)
            
            with open(filepath, "w", encoding="utf-8") as f:
                json.dump(q, f, ensure_ascii=False, indent=2)
    
    print(f"{len(organized)} yil verisi {BY_YEAR_DIR}'e ayrildi")
    return organized


def organize_by_course(questions):
    """Soruları dersına ve tipine (zorunlu/selektion) göre sınıflandırır."""
    organized = {}
    
    for q in questions:
        course = q.get("ders", "bilgi_yok")
        course_type = q.get("tip", "bilgi_yok")
        
        # Anahtar: ders_tip
        key = f"{course}_{course_type}" if course != "bilgi_yok" else "bilgi_yok"
        
        if key not in organized:
            organized[key] = []
        organized[key].append(q)
    
    # Sınıflandırılanları kaydet
    for key in organized:
        parts = key.split("_", 1) if "_" in key else [key, "bilgi_yok"]
        course_name = parts[0].replace("_", " ")
        course_type = parts[1] if len(parts) > 1 else "bilgi_yok"
        
        safe_course = re.sub(r'[^\w\s-]', '', course_name).strip()
        safe_type = re.sub(r'[^\w\s-]', '', course_type).strip()
        filename = f"{safe_course}_{safe_type}.json"
        
        course_dir = os.path.join(BY_COURSE_DIR, safe_course)
        os.makedirs(course_dir, exist_ok=True)
        
        filepath = os.path.join(course_dir, filename)
        
        with open(filepath, "w", encoding="utf-8") as f:
            json.dump(organized[key], f, ensure_ascii=False, indent=2)
    
    print(f"{len(organized)} ders-tip kategorisi {BY_COURSE_DIR}'e ayrildi")
    return organized


def compute_course_stats(all_questions):
    """Sorular üzerinden istatistik hesapla."""
    stats = {
        "total": len(all_questions),
        "years": set(),
        "compulsory": 0,
        "elective": 0,
        "unknown_course": 0,
        "course_breakdown": {}
    }
    
    for q in all_questions:
        y = q.get("yil", "bilgi_yok")
        if y != "bilgi_yok" and y.isdigit():
            stats["years"].add(int(y))
        
        course = q.get("ders", "bilgi_yok")
        ctype = q.get("tip", "bilgi_yok")
        
        if course == "bilgi_yok":
            stats["unknown_course"] += 1
        else:
            if course not in stats["course_breakdown"]:
                stats["course_breakdown"][course] = {"zorunlu": 0, "secmeli": 0, "bilgi_yok": 0}
            if ctype == "zorunlu":
                stats["course_breakdown"][course]["zorunlu"] += 1
                stats["compulsory"] += 1
            elif ctype == "secmeli":
                stats["course_breakdown"][course]["secmeli"] += 1
                stats["elective"] += 1
            else:
                stats["course_breakdown"][course]["bilgi_yok"] += 1
                stats["unknown_course"] += 1
    
    stats["years"] = sorted(stats["years"])
    return stats


def main():
    """Ana islev - verileri topla ve organize et."""
    print("=" * 60)
    print("AÖL Çıkmış Soru Toplama Projesi")
    print("=" * 60)
    print(f"Tarih: {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}")
    print()
    
    # 1. Verileri topla
    all_questions = []
    
    # aciklise.net'ten çek (eski veriler: 2008-2019)
    aciklise_qs = fetch_aciklise_archive()
    all_questions.extend(aciklise_qs)
    
    # aol.meb.gov.tr'ten çek (2014-2026 verileri)
    aol_meb_qs = fetch_aol_meb_archive()
    all_questions.extend(aol_meb_qs)
    
    # aolsoru.com'ten çek (ek veri)
    aolsoru_qs = fetch_aolsoru_archive()
    all_questions.extend(aolsoru_qs)
    
    # Tekrar edenleri kaldir (link bazinda)
    seen_links = set()
    unique_questions = []
    for q in all_questions:
        link = q.get("linkler", [""])[0] if q.get("linkler") else ""
        if link and link not in seen_links:
            seen_links.add(link)
            unique_questions.append(q)
    
    all_questions = unique_questions
    
    print(f"\nToplam {len(all_questions)} tekil kayit toplandi")
    
    # 2. Veriyi kaydet
    if all_questions:
        save_question_data(all_questions)
    
    # 3. Yılına göre organize
    print("\nYılına göre sınıflandıriliyor...")
    organize_by_year(all_questions)
    
    # 4. Ders ve tip (zorunlu/selektion) göre organize
    print("\nDers ve tip (zorunlu/seleksiyon) göre sınıflandıriliyor...")
    organize_by_course(all_questions)
    
    # 5. İstatistikleri hesapla ve raporla
    print("\nIstistikler hesaplaniyor...")
    stats = compute_course_stats(all_questions)
    
    # 6. Özet raporu
    print("\n" + "=" * 60)
    print("PROJE TAMAMLANDI!")
    print("=" * 60)
    print("Kaydedilen dosyalar:")
    print(f"  - {RAW_DIR}/ (ham veriler)")
    print(f"  - {PROCESSED_DIR}/ (işlenmis veri)")
    print(f"  - {BY_YEAR_DIR}/ (yilina gore)")
    print(f"  - {BY_COURSE_DIR}/ (ders ve tip siniflandirmasi)")
    
    print(f"\nIstistikler:")
    print(f"  - Toplam veri kaydi: {stats['total']}")
    if stats["years"]:
        print(f"  - Veri aralığı: {min(stats['years'])} - {max(stats['years'])} (yillar)")
    else:
        print(f"  - Veri aralığı: veri yok")
    print(f"  - Zorunlu ders soruları: {stats['compulsory']}")
    print(f"  - Seçmeli ders soruları: {stats['elective']}")
    print(f"  - Ders bilgisi bulunamadı: {stats['unknown_course']}")
    print(f"  - Tarih aralığı: {len(stats['years'])} farklı yil")
    
    print(f"\nSınıflandırılmış dersler:")
    for course in sorted(stats["course_breakdown"].keys()):
        breakdown = stats["course_breakdown"][course]
        total_course = breakdown["zorunlu"] + breakdown["secmeli"] + breakdown["bilgi_yok"]
        print(f"  - {course}: {breakdown['zorunlu']} zorunlu, {breakdown['secmeli']} secmeli, {breakdown['bilgi_yok']} bilinmiyor (toplam: {total_course})")
    
    if stats["years"]:
        print(f"\nEn eski veri: {min(stats['years'])} yilinden")
        print(f"Yeni veri: {max(stats['years'])} yilinden")
    else:
        print("\nVeri aralığı belirlenemedi")
    
    print("=" * 60)


if __name__ == "__main__":
    main()