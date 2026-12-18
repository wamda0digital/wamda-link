package com.shilapi.xcertplay

/** Models per brand, most common in Algeria and North Africa first. */
internal object CarModels {
    fun of(brand: CarBrand): List<String> = when (brand) {
        CarBrand.GEELY -> listOf("Coolray", "Coolray L", "Emgrand", "GX3 Pro", "Tugella", "Azkarra", "Okavango", "Monjaro", "Atlas", "Atlas Pro", "Starray", "Preface", "Geometry C", "Galaxy E5", "Boyue")
        CarBrand.BYD -> listOf("Atto 3", "Seal", "Seal U", "Dolphin", "Han", "Tang", "Song Plus", "Song Pro", "Qin Plus", "Yuan Plus", "Seagull", "Sealion 7", "Shark")
        CarBrand.CHERY -> listOf("Tiggo 2 Pro", "Tiggo 4 Pro", "Tiggo 7 Pro", "Tiggo 8 Pro", "Tiggo 7 Pro Max", "Tiggo 8 Pro Max", "Arrizo 5", "Arrizo 6 Pro", "Arrizo 8", "Tiggo 3", "QQ")
        CarBrand.CHANGAN -> listOf("CS35 Plus", "CS55 Plus", "CS75 Plus", "CS85", "CS95", "Alsvin", "Eado Plus", "UNI-T", "UNI-K", "UNI-V", "Hunter")
        CarBrand.HAVAL -> listOf("Jolion", "H6", "H6 GT", "H9", "Dargo", "M6", "H2")
        CarBrand.TANK -> listOf("300", "500", "700")
        CarBrand.JETOUR -> listOf("Dashing", "X70", "X70 Plus", "X90 Plus", "T2", "X50")
        CarBrand.OMODA -> listOf("C5", "S5", "E5", "C7")
        CarBrand.EXEED -> listOf("LX", "TXL", "VX", "RX")
        CarBrand.LYNK -> listOf("01", "02", "03", "05", "06", "08", "09")
        CarBrand.ZEEKR -> listOf("001", "X", "007", "009", "7X")
        CarBrand.MG -> listOf("ZS", "ZS EV", "MG3", "MG4", "MG5", "MG6", "HS", "RX5", "RX8", "GT", "One", "Cyberster")
        CarBrand.GAC -> listOf("GS3", "GS4", "GS8", "GA4", "GA6", "GA8", "Empow", "Emkoo", "M8")
        CarBrand.HONGQI -> listOf("H5", "H9", "HS5", "HS7", "E-HS9")
        CarBrand.TOYOTA -> listOf("Corolla", "Yaris", "Hilux", "Land Cruiser", "Land Cruiser Prado", "RAV4", "Fortuner", "Camry", "C-HR", "Corolla Cross", "Rush", "Raize", "Hiace")
        CarBrand.LEXUS -> listOf("NX", "RX", "UX", "ES", "LX", "GX", "IS")
        CarBrand.NISSAN -> listOf("Qashqai", "X-Trail", "Juke", "Micra", "Sunny", "Navara", "Patrol", "Kicks", "Sentra", "Altima")
        CarBrand.HONDA -> listOf("Civic", "CR-V", "HR-V", "Accord", "City", "Jazz", "ZR-V")
        CarBrand.MAZDA -> listOf("CX-5", "CX-30", "CX-3", "Mazda2", "Mazda3", "Mazda6", "CX-60", "BT-50")
        CarBrand.MITSUBISHI -> listOf("L200", "Pajero", "Pajero Sport", "Outlander", "ASX", "Eclipse Cross", "Attrage", "Space Star", "Xpander")
        CarBrand.HYUNDAI -> listOf("Tucson", "Accent", "i10", "Grand i10", "i20", "Creta", "Elantra", "Santa Fe", "Kona", "Venue", "Bayon", "i30", "Sonata", "H-1")
        CarBrand.KIA -> listOf("Picanto", "Sportage", "Rio", "Seltos", "Sonet", "Cerato", "K5", "Sorento", "Stonic", "Niro", "EV6")
        CarBrand.VOLKSWAGEN -> listOf("Golf", "Polo", "Tiguan", "T-Roc", "Passat", "Caddy", "Amarok", "Touareg", "Jetta", "T-Cross", "Taigo", "ID.4")
        CarBrand.SKODA -> listOf("Octavia", "Fabia", "Kamiq", "Karoq", "Kodiaq", "Superb", "Scala", "Rapid")
        CarBrand.AUDI -> listOf("A3", "A4", "A5", "A6", "Q2", "Q3", "Q5", "Q7", "Q8", "e-tron")
        CarBrand.MERCEDES -> listOf("C-Class", "E-Class", "A-Class", "GLA", "GLC", "GLE", "CLA", "S-Class", "G-Class", "Sprinter", "Vito")
        CarBrand.BMW -> listOf("1 Series", "3 Series", "5 Series", "X1", "X3", "X5", "X6", "2 Series", "4 Series", "7 Series", "iX")
        CarBrand.FORD -> listOf("Focus", "Fiesta", "Ranger", "Kuga", "Puma", "EcoSport", "Transit", "Mustang", "Territory", "Explorer")
        CarBrand.CHEVROLET -> listOf("Spark", "Aveo", "Sail", "Captiva", "Cruze", "Onix", "Tracker", "Groove", "Malibu", "Tahoe")
        CarBrand.RENAULT -> listOf("Clio", "Symbol", "Megane", "Captur", "Kadjar", "Austral", "Koleos", "Arkana", "Kangoo", "Logan", "Sandero", "Duster", "Express")
        CarBrand.PEUGEOT -> listOf("208", "2008", "301", "308", "3008", "5008", "508", "Partner", "Rifter", "Landtrek", "Boxer")
        CarBrand.OTHER -> emptyList()
    }
}
