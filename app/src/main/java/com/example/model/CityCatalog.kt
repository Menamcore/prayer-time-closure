package com.example.model

object CityCatalog {
  val all: List<CityPreset> =
    listOf(
      // Western Libya
      CityPreset("tripoli", "Tripoli", "طرابلس", CityRegion.WEST, 32.89, 13.19, 2.0),
      CityPreset("kikla", "Kikla (Kala)", "القلعة", CityRegion.WEST, 32.62, 12.73, 2.0),
      CityPreset("gharyan", "Gharyan", "غريان", CityRegion.WEST, 32.17, 13.02, 2.0),
      CityPreset("yefren", "Yefren", "يفرن", CityRegion.WEST, 32.06, 12.53, 2.0),
      CityPreset("jadu", "Jadu", "جادو", CityRegion.WEST, 31.99, 12.00, 2.0),
      CityPreset("nalut", "Nalut", "نالوت", CityRegion.WEST, 31.87, 10.98, 2.0),
      CityPreset("mizda", "Mizda", "مزدة", CityRegion.WEST, 31.44, 13.00, 2.0),
      CityPreset("zawiya", "Zawiya", "الزاوية", CityRegion.WEST, 32.76, 12.73, 2.0),
      CityPreset("sabratha", "Sabratha", "صبراتة", CityRegion.WEST, 32.79, 12.49, 2.0),
      CityPreset("zuwara", "Zuwara", "زوارة", CityRegion.WEST, 32.93, 12.08, 2.0),
      CityPreset("tarhuna", "Tarhuna", "ترهونة", CityRegion.WEST, 32.43, 13.63, 2.0),
      CityPreset("khoms", "Khoms", "الخمس", CityRegion.WEST, 32.65, 14.26, 2.0),
      CityPreset("zliten", "Zliten", "زليتن", CityRegion.WEST, 32.47, 14.57, 2.0),
      CityPreset("misrata", "Misrata", "مصراتة", CityRegion.WEST, 32.38, 15.09, 2.0),
      CityPreset("bani_walid", "Bani Walid", "بني وليد", CityRegion.WEST, 31.76, 14.01, 2.0),
      CityPreset("sirte", "Sirte", "سرت", CityRegion.WEST, 31.21, 16.59, 2.0),
      // Eastern Libya
      CityPreset("ajdabiya", "Ajdabiya", "أجدابيا", CityRegion.EAST, 30.76, 20.23, 2.0),
      CityPreset("benghazi", "Benghazi", "بنغازي", CityRegion.EAST, 32.12, 20.07, 2.0),
      CityPreset("al_marj", "Al Marj", "المرج", CityRegion.EAST, 32.49, 20.83, 2.0),
      CityPreset("shahhat", "Shahhat", "شحات", CityRegion.EAST, 32.82, 21.86, 2.0),
      CityPreset("bayda", "Bayda", "البيضاء", CityRegion.EAST, 32.77, 21.75, 2.0),
      CityPreset("derna", "Derna", "درنة", CityRegion.EAST, 32.77, 22.64, 2.0),
      CityPreset("tobruk", "Tobruk", "طبرق", CityRegion.EAST, 32.08, 23.96, 2.0),
      // Southern Libya
      CityPreset("ghadames", "Ghadames", "غدامس", CityRegion.SOUTH, 30.13, 9.50, 2.0),
      CityPreset("sabha", "Sabha", "سبها", CityRegion.SOUTH, 27.04, 14.43, 2.0),
      CityPreset("brak", "Brak", "براك", CityRegion.SOUTH, 27.55, 14.27, 2.0),
      CityPreset("awbari", "Awbari", "أوباري", CityRegion.SOUTH, 26.59, 12.78, 2.0),
      CityPreset("murzuq", "Murzuq", "مرزق", CityRegion.SOUTH, 25.92, 13.92, 2.0),
      CityPreset("ghat", "Ghat", "غات", CityRegion.SOUTH, 24.96, 10.17, 2.0),
      CityPreset("kufra", "Kufra", "الكفرة", CityRegion.SOUTH, 24.19, 23.29, 2.0),
      // Regional & Global Presets
      CityPreset("tunis", "Tunis", "تونس", CityRegion.GLOBAL, 36.81, 10.18, 1.0),
      CityPreset("cairo", "Cairo", "القاهرة", CityRegion.GLOBAL, 30.04, 31.24, 2.0),
      CityPreset("makkah", "Makkah", "مكة المكرمة", CityRegion.GLOBAL, 21.42, 39.83, 3.0),
      CityPreset("madinah", "Madinah", "المدينة المنورة", CityRegion.GLOBAL, 24.47, 39.61, 3.0),
      CityPreset("istanbul", "Istanbul", "إسطنبول", CityRegion.GLOBAL, 41.01, 28.98, 3.0),
      CityPreset("london", "London", "لندن", CityRegion.GLOBAL, 51.51, -0.13, 0.0),
    )

  fun findById(id: String?): CityPreset? = all.firstOrNull { it.id == id }
}
