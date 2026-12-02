package com.example.domain

import com.example.data.model.StudentEntity
import com.example.data.model.StudentRegisterEntity

object IdFormatters {
    fun cleanIdValue(value: String?): String {
        if (value.isNullOrBlank()) return ""
        return value.replace(Regex("[\\s\\-_]"), "").trim()
    }

    fun formatSamagraId(value: String?): String {
        val digits = (value ?: "").filter { it.isDigit() }.take(9)
        return when {
            digits.length <= 3 -> digits
            digits.length <= 6 -> "${digits.substring(0, 3)} ${digits.substring(3)}"
            else -> "${digits.substring(0, 3)} ${digits.substring(3, 6)} ${digits.substring(6)}"
        }
    }

    fun formatApaarId(value: String?): String {
        val digits = (value ?: "").filter { it.isDigit() }.take(12)
        return when {
            digits.length <= 4 -> digits
            digits.length <= 8 -> "${digits.substring(0, 4)} ${digits.substring(4)}"
            else -> "${digits.substring(0, 4)} ${digits.substring(4, 8)} ${digits.substring(8)}"
        }
    }

    fun formatPenNumber(value: String?): String {
        val cleaned = cleanIdValue(value).take(11)
        return when {
            cleaned.length <= 4 -> cleaned
            cleaned.length <= 8 -> "${cleaned.substring(0, 4)} ${cleaned.substring(4)}"
            else -> "${cleaned.substring(0, 4)} ${cleaned.substring(4, 8)} ${cleaned.substring(8)}"
        }
    }

    fun canonicalizeGender(value: String?): String {
        val str = value?.trim() ?: return "Male"
        if (str.isEmpty()) return "Male"
        val clean = str.lowercase().replace(Regex("[^a-z0-9\\u0900-\\u097F]"), "")
        return when {
            clean in setOf("female", "f", "2", "girl", "girls", "balika", "ladki", "mahila", "chhatra", "बालिका", "लड़की", "महिला", "छात्रा", "स्त्री") ||
                clean.contains("female") || clean.contains("बालिका") || clean.contains("छात्रा") -> "Female"
            clean in setOf("male", "m", "1", "boy", "boys", "balak", "ladka", "purush", "chhatr", "बालक", "लड़का", "पुरुष", "छात्र") ||
                clean.contains("male") || clean.contains("बालक") || clean.contains("छात्र") -> "Male"
            else -> str
        }
    }

    fun extractNumericScholarNo(scholarNo: String?): Int {
        if (scholarNo.isNullOrBlank()) return Int.MAX_VALUE
        val match = Regex("\\d+").find(scholarNo) ?: return Int.MAX_VALUE
        return match.value.toIntOrNull() ?: Int.MAX_VALUE
    }

    fun getRegisterForStudent(
        student: StudentEntity,
        registers: List<StudentRegisterEntity>
    ): StudentRegisterEntity? {
        val num = extractNumericScholarNo(student.scholarNo)
        if (num == Int.MAX_VALUE) return null
        return registers.firstOrNull { num in it.scholarFrom..it.scholarTo }
    }

    fun formatDateDDMMYYYY(raw: String?): String {
        val str = raw?.trim()?.substringBefore("T") ?: return ""
        if (str.isEmpty()) return ""
        if (Regex("^\\d{2}-\\d{2}-\\d{4}$").matches(str)) return str
        val ymd = Regex("^(\\d{4})[-/](\\d{1,2})[-/](\\d{1,2})$").find(str)
        if (ymd != null) {
            val (y, m, d) = ymd.destructured
            return "${d.padStart(2, '0')}-${m.padStart(2, '0')}-$y"
        }
        val dmy = Regex("^(\\d{1,2})[-/](\\d{1,2})[-/](\\d{4})$").find(str)
        if (dmy != null) {
            val (d, m, y) = dmy.destructured
            return "${d.padStart(2, '0')}-${m.padStart(2, '0')}-$y"
        }
        return str
    }

    private val hindiNumbers = mapOf(
        1 to "एक", 2 to "दो", 3 to "तीन", 4 to "चार", 5 to "पाँच", 6 to "छह", 7 to "सात", 8 to "आठ", 9 to "नौ", 10 to "दस",
        11 to "ग्यारह", 12 to "बारह", 13 to "तेरह", 14 to "चौदह", 15 to "पंद्रह", 16 to "सोलह", 17 to "सत्रह", 18 to "अठारह", 19 to "उन्नीस", 20 to "बीस",
        21 to "इक्कीस", 22 to "बाईस", 23 to "तेईस", 24 to "चौबीस", 25 to "पच्चीस", 26 to "छब्बीस", 27 to "सत्ताईस", 28 to "अट्ठाईस", 29 to "उनतीस", 30 to "तीस",
        31 to "इकतीस", 32 to "बत्तीस", 33 to "तैंतीस", 34 to "चौंतीस", 35 to "पैंतीस", 36 to "छत्तीस", 37 to "सैंतीस", 38 to "अड़तीस", 39 to "उनतालीस", 40 to "चालीस",
        41 to "इकतालीस", 42 to "बयालीस", 43 to "तैंतीस", 44 to "चवालीस", 45 to "पैंतालीस", 46 to "छियालीस", 47 to "सैंतालीस", 48 to "अड़तालीस", 49 to "उनचास", 50 to "पचास",
        51 to "इक्यावन", 52 to "बावन", 53 to "तिरेपन", 54 to "चौवन", 55 to "पचपन", 56 to "छप्पन", 57 to "सत्तावन", 58 to "अट्ठावन", 59 to "उनसठ", 60 to "साठ",
        61 to "इकसठ", 62 to "बासठ", 63 to "तिरसठ", 64 to "चौंसठ", 65 to "पैंसठ", 66 to "छियासठ", 67 to "सरसठ", 68 to "अड़सठ", 69 to "उनहत्तर", 70 to "सत्तर",
        71 to "इकहत्तर", 72 to "बहत्तर", 73 to "तिहत्तर", 74 to "चौहत्तर", 75 to "पचहत्तर", 76 to "छहत्तर", 77 to "सतहत्तर", 78 to "अठहत्तर", 79 to "उन्यासी", 80 to "अस्सी",
        81 to "इक्यासी", 82 to "बयासी", 83 to "तिरासी", 84 to "चौरासी", 85 to "पचासी", 86 to "छियासी", 87 to "सत्तासी", 88 to "अठासी", 89 to "नवासी", 90 to "नब्बे",
        91 to "इक्यानवे", 92 to "बानवे", 93 to "तिरानवे", 94 to "चौरानवे", 95 to "पंचानवे", 96 to "छियानवे", 97 to "सत्तानवे", 98 to "अट्ठानवे", 99 to "निन्यानवे"
    )

    private val hindiMonths = mapOf(
        1 to "जनवरी", 2 to "फरवरी", 3 to "मार्च", 4 to "अप्रैल", 5 to "मई", 6 to "जून",
        7 to "जुलाई", 8 to "अगस्त", 9 to "सितंबर", 10 to "अक्टूबर", 11 to "नवंबर", 12 to "दिसंबर"
    )

    fun convertDobToHindiWords(dateStr: String?): String {
        val raw = dateStr?.trim() ?: return ""
        if (raw.isEmpty()) return ""
        val parts = raw.split(Regex("[-/]"))
        if (parts.size != 3) return ""
        val day: Int
        val month: Int
        val year: Int
        if (parts[0].length == 4) {
            year = parts[0].toIntOrNull() ?: return ""
            month = parts[1].toIntOrNull() ?: return ""
            day = parts[2].toIntOrNull() ?: return ""
        } else {
            day = parts[0].toIntOrNull() ?: return ""
            month = parts[1].toIntOrNull() ?: return ""
            year = parts[2].toIntOrNull() ?: return ""
        }
        if (day !in 1..31 || month !in 1..12) return ""
        val dayWord = hindiNumbers[day] ?: day.toString()
        val monthWord = hindiMonths[month] ?: month.toString()
        val yearWord = when {
            year in 2000..2099 -> {
                val rem = year - 2000
                if (rem == 0) "दो हजार" else "दो हजार ${hindiNumbers[rem] ?: rem}"
            }
            year in 1900..1999 -> {
                val rem = year - 1900
                if (rem == 0) "उन्नीस सौ" else "उन्नीस सौ ${hindiNumbers[rem] ?: rem}"
            }
            else -> year.toString()
        }
        return "$dayWord $monthWord $yearWord"
    }
}
