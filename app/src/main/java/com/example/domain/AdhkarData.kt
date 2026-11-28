package com.example.domain

data class TasbihPreset(
    val titleAr: String,
    val targetCount: Int,
    val virtueAr: String
)

enum class DhikrCategory(val titleAr: String) {
    MORNING("أذكار الصباح"),
    EVENING("أذكار المساء"),
    AFTER_PRAYER("بعد الصلاة")
}

data class DhikrItem(
    val id: String,
    val category: DhikrCategory,
    val textAr: String,
    val repeatCount: Int,
    val noteAr: String
)

object AdhkarData {
    val tasbihPresets = listOf(
        TasbihPreset("سبحان الله", 33, "من أذكار دبر كل صلاة مكتوبة"),
        TasbihPreset("الحمد لله", 33, "تملأ الميزان وتزيد البركة"),
        TasbihPreset("الله أكبر", 33, "تعظيمًا لله بعد كل صلاة"),
        TasbihPreset("أستغفر الله العظيم", 100, "الاستغفار يفتح أبواب الرزق والفرج"),
        TasbihPreset("لا إله إلا الله وحده لا شريك له", 100, "حرز من الشيطان وأجر عظيم"),
        TasbihPreset("اللهم صلِّ وسلم على نبينا محمد", 100, "من صلى عليَّ صلاة صلى الله عليه بها عشراً")
    )

    val adhkarList = listOf(
        // أذكار الصباح
        DhikrItem(
            id = "m1",
            category = DhikrCategory.MORNING,
            textAr = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ.",
            repeatCount = 1,
            noteAr = "ذكر الاستفتاح الصباحي"
        ),
        DhikrItem(
            id = "m2",
            category = DhikrCategory.MORNING,
            textAr = "اللَّهُمَّ بِكَ أَصْبَحْنَا، وَبِكَ أَمْسَيْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ النُّشُورُ.",
            repeatCount = 1,
            noteAr = "يُقال مرة واحدة صباحاً"
        ),
        DhikrItem(
            id = "m3",
            category = DhikrCategory.MORNING,
            textAr = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ.",
            repeatCount = 3,
            noteAr = "من قالها ثلاثاً لم يضره شيء"
        ),
        DhikrItem(
            id = "m4",
            category = DhikrCategory.MORNING,
            textAr = "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ نَبِيًّا.",
            repeatCount = 3,
            noteAr = "ثلاث مرات صباحاً"
        ),
        DhikrItem(
            id = "m5",
            category = DhikrCategory.MORNING,
            textAr = "حَسْبِيَ اللَّهُ لَا إِلَهَ إِلَّا هُوَ عَلَيْهِ تَوَكَّلْتُ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ.",
            repeatCount = 7,
            noteAr = "سبع مرات كفاه الله ما أهمه"
        ),

        // أذكار المساء
        DhikrItem(
            id = "e1",
            category = DhikrCategory.EVENING,
            textAr = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ.",
            repeatCount = 1,
            noteAr = "ذكر الاستفتاح المسائي"
        ),
        DhikrItem(
            id = "e2",
            category = DhikrCategory.EVENING,
            textAr = "اللَّهُمَّ بِكَ أَمْسَيْنَا، وَبِكَ أَصْبَحْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ الْمَصِيرُ.",
            repeatCount = 1,
            noteAr = "يُقال مرة واحدة مساءً"
        ),
        DhikrItem(
            id = "e3",
            category = DhikrCategory.EVENING,
            textAr = "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ.",
            repeatCount = 3,
            noteAr = "ثلاث مرات للحفظ المسائي"
        ),
        DhikrItem(
            id = "e4",
            category = DhikrCategory.EVENING,
            textAr = "اللَّهُمَّ عَافِنِي فِي بَدَنِي، اللَّهُمَّ عَافِنِي فِي سَمْعِي، اللَّهُمَّ عَافِنِي فِي بَصَرِي، لَا إِلَهَ إِلَّا أَنْتَ.",
            repeatCount = 3,
            noteAr = "ثلاث مرات مساءً"
        ),

        // أذكار بعد الصلاة
        DhikrItem(
            id = "p1",
            category = DhikrCategory.AFTER_PRAYER,
            textAr = "أَسْتَغْفِرُ اللَّهَ (ثلاثاً)، اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ.",
            repeatCount = 1,
            noteAr = "فور التسليم من الصلاة"
        ),
        DhikrItem(
            id = "p2",
            category = DhikrCategory.AFTER_PRAYER,
            textAr = "اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ، وَشُكْرِكَ، وَحُسْنِ عِبَادَتِكَ.",
            repeatCount = 1,
            noteAr = "وصية النبي ﷺ بعد كل صلاة"
        ),
        DhikrItem(
            id = "p3",
            category = DhikrCategory.AFTER_PRAYER,
            textAr = "اللَّهُ لَا إِلَهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ لَهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ...",
            repeatCount = 1,
            noteAr = "آية الكرسي دبر كل صلاة مكتوبة"
        ),
        DhikrItem(
            id = "p4",
            category = DhikrCategory.AFTER_PRAYER,
            textAr = "سُبْحَانَ اللَّهِ (33) • الْحَمْدُ لِلَّهِ (33) • اللَّهُ أَكْبَرُ (33) • ثُمَّ تَمَامُ الْمِائَةِ: لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ.",
            repeatCount = 1,
            noteAr = "غُفرت خطاياه وإن كانت مثل زبد البحر"
        )
    )
}
