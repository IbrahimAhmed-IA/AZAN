package com.example.domain

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

data class Governorate(
    val id: String,
    val nameAr: String,
    val regionAr: String,
    val latitude: Double,
    val longitude: Double
)

object EgyptGovernorates {
    const val DEFAULT_ID = "cairo"

    // Kaaba coordinates in Makkah
    private const val KAABA_LAT = 21.422487
    private const val KAABA_LON = 39.826206

    val all: List<Governorate> = listOf(
        Governorate("cairo", "القاهرة", "القاهرة الكبرى", 30.0444, 31.2357),
        Governorate("giza", "الجيزة", "القاهرة الكبرى", 30.0131, 31.2089),
        Governorate("alexandria", "الإسكندرية", "الإسكندرية", 31.2001, 29.9187),
        Governorate("qalyubia", "القليوبية", "القاهرة الكبرى", 30.4660, 31.1848),
        Governorate("dakahlia", "الدقهلية", "الدلتا", 31.0409, 31.3785),
        Governorate("sharqia", "الشرقية", "الدلتا", 30.5877, 31.5020),
        Governorate("gharbia", "الغربية", "الدلتا", 30.7865, 31.0004),
        Governorate("monufia", "المنوفية", "الدلتا", 30.5526, 31.0090),
        Governorate("beheira", "البحيرة", "الدلتا", 31.0364, 30.4682),
        Governorate("kafr_el_sheikh", "كفر الشيخ", "الدلتا", 31.1107, 30.9388),
        Governorate("damietta", "دمياط", "الدلتا", 31.4175, 31.8144),
        Governorate("port_said", "بورسعيد", "مدن القناة", 31.2653, 32.3019),
        Governorate("ismailia", "الإسماعيلية", "مدن القناة", 30.5965, 32.2715),
        Governorate("suez", "السويس", "مدن القناة", 29.9668, 32.5498),
        Governorate("faiyum", "الفيوم", "شمال الصعيد", 29.3084, 30.8428),
        Governorate("beni_suef", "بني سويف", "شمال الصعيد", 29.0661, 31.0994),
        Governorate("minya", "المنيا", "شمال الصعيد", 28.0871, 30.7618),
        Governorate("asyut", "أسيوط", "وسط الصعيد", 27.1783, 31.1859),
        Governorate("sohag", "سوهاج", "جنوب الصعيد", 26.5569, 31.6948),
        Governorate("qena", "قنا", "جنوب الصعيد", 26.1551, 32.7160),
        Governorate("luxor", "الأقصر", "جنوب الصعيد", 25.6872, 32.6396),
        Governorate("aswan", "أسوان", "جنوب الصعيد", 24.0889, 32.8998),
        Governorate("red_sea", "البحر الأحمر", "البحر الأحمر", 27.2579, 33.8116),
        Governorate("new_valley", "الوادي الجديد", "الصحراء الغربية", 25.4390, 30.5586),
        Governorate("matrouh", "مطروح", "الساحل الشمالي", 31.3543, 27.2373),
        Governorate("north_sinai", "شمال سيناء", "سيناء", 31.1321, 33.8033),
        Governorate("south_sinai", "جنوب سيناء", "سيناء", 28.2417, 33.6222)
    )

    fun findById(id: String): Governorate = all.firstOrNull { it.id == id } ?: all.first()

    /**
     * Calculates true Qibla bearing in degrees clockwise from geographic North (0..360)
     * using spherical trigonometry.
     */
    fun calculateQiblaBearing(latitude: Double, longitude: Double): Double {
        val phi1 = Math.toRadians(latitude)
        val phi2 = Math.toRadians(KAABA_LAT)
        val deltaLambda = Math.toRadians(KAABA_LON - longitude)
        val y = sin(deltaLambda) * cos(phi2)
        val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(deltaLambda)
        val bearing = Math.toDegrees(atan2(y, x))
        return (bearing + 360.0) % 360.0
    }
}
