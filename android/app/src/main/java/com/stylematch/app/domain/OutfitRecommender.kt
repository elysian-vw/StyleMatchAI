package com.stylematch.app.domain

import com.stylematch.app.ml.FashionColor

enum class Occasion(val label: String) {
    CASUAL("Casual / Kuliah"),
    SMART_CASUAL("Smart Casual"),
    FORMAL("Formal / Presentasi"),
    OUTDOOR("Outdoor / Hangout"),
}

data class ColorSwatch(
    val name: String,
    val argb: Long,
    val hexCode: String,
)

data class OutfitRecommendation(
    val categoryDisplayName: String,
    val harmonyStyle: String,
    val matchingPalette: List<ColorSwatch>,
    val recommendedItems: List<String>,
    val stylingTip: String,
)

object OutfitRecommender {

    private val categoryLabels = mapOf(
        "t-shirt" to "Kaos (T-Shirt)",
        "shirt" to "Kemeja (Shirt)",
        "longsleeve" to "Atasan Lengan Panjang (Longsleeve)",
        "outwear" to "Jaket / Luaran (Outwear)",
        "pants" to "Celana Panjang (Pants)",
        "shorts" to "Celana Pendek (Shorts)",
        "skirt" to "Rok (Skirt)",
        "dress" to "Gaun / Terusan (Dress)",
        "shoes" to "Sepatu (Shoes)",
        "hat" to "Topi (Hat)",
    )

    fun getCategoryDisplayName(rawLabel: String): String {
        return categoryLabels[rawLabel.lowercase()] ?: rawLabel.replaceFirstChar { it.uppercase() }
    }

    fun recommend(
        rawLabel: String,
        dominantColor: FashionColor,
        occasion: Occasion,
    ): OutfitRecommendation {
        val label = rawLabel.lowercase()
        val displayCategory = getCategoryDisplayName(label)
        val (harmonyName, palette) = harmoniousColorsFor(dominantColor)
        val c1 = palette[0].name
        val c2 = palette[1].name
        val c3 = palette[2].name

        val items = when (label) {
            "t-shirt" -> when (occasion) {
                Occasion.FORMAL -> listOf(
                    "Luaran: Blazer atau Jas ringan warna $c1",
                    "Bawahan: Celana Bahan / Chino warna $c2",
                    "Sepatu: Loafers atau Sneakers kulit polos warna $c3",
                )
                Occasion.SMART_CASUAL -> listOf(
                    "Luaran: Kemeja Flanel / Overshirt terbuka warna $c1",
                    "Bawahan: Celana Chino slim-fit warna $c2",
                    "Sepatu: Sneakers minimalis warna $c3",
                )
                Occasion.OUTDOOR -> listOf(
                    "Luaran: Jaket Denim atau Windbreaker warna $c1",
                    "Bawahan: Celana Cargo / Jeans warna $c2",
                    "Sepatu: Sneakers kasual atau Trail shoes warna $c3",
                )
                Occasion.CASUAL -> listOf(
                    "Bawahan: Celana Jeans atau Chino santai warna $c1",
                    "Sepatu: Sneakers kanvas warna $c2",
                    "Aksesori: Jam tangan atau Tote bag warna $c3",
                )
            }

            "shirt" -> when (occasion) {
                Occasion.FORMAL -> listOf(
                    "Bawahan: Celana Bahan / Slack rapi warna $c1",
                    "Sepatu: Pantofel / Derby atau Loafers warna $c2",
                    "Aksesori: Ikat pinggang & jam tangan bernuansa $c3",
                )
                Occasion.SMART_CASUAL -> listOf(
                    "Bawahan: Celana Chino atau Dark Jeans warna $c1",
                    "Sepatu: Sneakers kulit bersih atau Loafers warna $c2",
                    "Opsi Tambahan: Gulung lengan kemeja + jam tangan warna $c3",
                )
                Occasion.OUTDOOR -> listOf(
                    "Dalam: Kaos polos tipis warna $c1 (kemeja dibuka sebagai outer)",
                    "Bawahan: Celana Jeans atau Celana Pendek chino warna $c2",
                    "Sepatu: Sneakers harian warna $c3",
                )
                Occasion.CASUAL -> listOf(
                    "Bawahan: Celana Jeans atau Chino santai warna $c1",
                    "Sepatu: Sneakers putih / warna $c2",
                    "Tas: Backpack kampus atau Sling bag warna $c3",
                )
            }

            "longsleeve" -> when (occasion) {
                Occasion.FORMAL -> listOf(
                    "Luaran: Vest rajut atau Blazer warna $c1",
                    "Bawahan: Celana Kain rapi warna $c2",
                    "Sepatu: Loafers atau Boots kulit warna $c3",
                )
                else -> listOf(
                    "Bawahan: Celana Cargo, Jeans, atau Chino warna $c1",
                    "Sepatu: Sneakers retro / Slip-on warna $c2",
                    "Pelengkap: Topi atau Tas selempang warna $c3",
                )
            }

            "outwear" -> when (occasion) {
                Occasion.FORMAL -> listOf(
                    "Dalam: Kemeja polos rapi warna $c1",
                    "Bawahan: Celana Bahan atau Chino gelap warna $c2",
                    "Sepatu: Sepatu Oxford / Loafers warna $c3",
                )
                else -> listOf(
                    "Dalam: Kaos polos / Crewneck warna $c1",
                    "Bawahan: Celana Jeans atau Cargo warna $c2",
                    "Sepatu: Sneakers atau Boots kasual warna $c3",
                )
            }

            "pants" -> when (occasion) {
                Occasion.FORMAL -> listOf(
                    "Atasan: Kemeja lengan panjang rapi warna $c1",
                    "Sepatu: Pantofel atau Loafers warna $c2",
                    "Aksesori: Ikat pinggang formal warna $c3",
                )
                Occasion.SMART_CASUAL -> listOf(
                    "Atasan: Polo shirt atau Kemeja kasual warna $c1",
                    "Luaran Opsional: Cardigan atau Overshirt warna $c2",
                    "Sepatu: Sneakers minimalis warna $c3",
                )
                else -> listOf(
                    "Atasan: Kaos polos / Graphic tee / Hoodie warna $c1",
                    "Luaran: Jaket santai warna $c2",
                    "Sepatu: Sneakers harian warna $c3",
                )
            }

            "shorts" -> listOf(
                "Atasan: Kaos santai atau Kemeja linen lengan pendek warna $c1",
                "Sepatu: Slip-on, Sandal kasual, atau Sneakers rendah warna $c2",
                "Pelengkap: Topi atau Kacamata bernuansa $c3 (Cocok untuk santai/outdoor)",
            )

            "skirt" -> when (occasion) {
                Occasion.FORMAL -> listOf(
                    "Atasan: Blus atau Kemeja rapi dimasukkan warna $c1",
                    "Luaran: Blazer / Cardigan berstruktur warna $c2",
                    "Sepatu: Flat shoes atau Heels bernuansa $c3",
                )
                else -> listOf(
                    "Atasan: Kaos fitted atau Blouse ringan warna $c1",
                    "Luaran: Cardigan tipis / Jaket denim warna $c2",
                    "Sepatu: Sneakers putih atau Flat shoes warna $c3",
                )
            }

            "dress" -> when (occasion) {
                Occasion.FORMAL -> listOf(
                    "Luaran: Blazer formal atau Shawl polos warna $c1",
                    "Sepatu: Heels atau Pointed flat shoes warna $c2",
                    "Tas: Clutch atau Hand bag warna $c3",
                )
                else -> listOf(
                    "Luaran: Jaket denim atau Cardigan santai warna $c1",
                    "Sepatu: Sneakers kasual atau Sandal bertali warna $c2",
                    "Tas: Shoulder bag / Sling bag warna $c3",
                )
            }

            "shoes" -> listOf(
                "Bawahan: Celana Chino atau Jeans warna $c1 agar sepatu tetap menonjol",
                "Atasan: Kemeja atau Kaos senada dengan aksen warna $c2",
                "Aksesori: Ikat pinggang atau Tas warna $c3 sebagai penyeimbang visual",
            )

            "hat" -> listOf(
                "Atasan: Kaos oversize, Hoodie, atau Jaket kasual warna $c1",
                "Bawahan: Celana Denim atau Cargo warna $c2",
                "Sepatu: Sneakers streetwear warna $c3",
            )

            else -> listOf(
                "Padukan dengan item pelengkap berwarna $c1",
                "Tambahkan aksen warna $c2 untuk keseimbangan kontras",
                "Gunakan alas kaki bernuansa netral $c3",
            )
        }

        val tip = buildStylingTip(displayCategory, dominantColor, harmonyName, occasion, palette)

        return OutfitRecommendation(
            categoryDisplayName = displayCategory,
            harmonyStyle = harmonyName,
            matchingPalette = palette,
            recommendedItems = items,
            stylingTip = tip,
        )
    }

    private fun harmoniousColorsFor(color: FashionColor): Pair<String, List<ColorSwatch>> {
        val swatches = when (color) {
            FashionColor.HITAM -> "Monokrom & Kontras Bersih" to listOf(
                FashionColor.PUTIH, FashionColor.ABU_ABU, FashionColor.KREM,
            )
            FashionColor.PUTIH -> "Netral Serbaguna" to listOf(
                FashionColor.NAVY, FashionColor.HITAM, FashionColor.KREM,
            )
            FashionColor.ABU_ABU -> "Minimalis Modern" to listOf(
                FashionColor.HITAM, FashionColor.PUTIH, FashionColor.NAVY,
            )
            FashionColor.NAVY -> "Kontras Elegan Klasik" to listOf(
                FashionColor.KREM, FashionColor.PUTIH, FashionColor.ABU_ABU,
            )
            FashionColor.BIRU -> "Kasual Segar" to listOf(
                FashionColor.PUTIH, FashionColor.KREM, FashionColor.HITAM,
            )
            FashionColor.KREM -> "Earth Tone Hangat" to listOf(
                FashionColor.COKELAT, FashionColor.NAVY, FashionColor.PUTIH,
            )
            FashionColor.COKELAT -> "Warm Earth Tone" to listOf(
                FashionColor.KREM, FashionColor.PUTIH, FashionColor.HIJAU_OLIVE,
            )
            FashionColor.HIJAU_OLIVE -> "Natural Utility Tone" to listOf(
                FashionColor.KREM, FashionColor.HITAM, FashionColor.COKELAT,
            )
            FashionColor.MERAH_MAROON -> "Bold Statement Seimbang" to listOf(
                FashionColor.HITAM, FashionColor.KREM, FashionColor.PUTIH,
            )
            FashionColor.KUNING_MUSTARD -> "Aksen Cerah Berimbang" to listOf(
                FashionColor.NAVY, FashionColor.HITAM, FashionColor.KREM,
            )
        }
        return swatches.first to swatches.second.map {
            ColorSwatch(name = it.displayName, argb = it.argb, hexCode = it.hexCode)
        }
    }

    private fun buildStylingTip(
        category: String,
        dominantColor: FashionColor,
        harmonyName: String,
        occasion: Occasion,
        palette: List<ColorSwatch>,
    ): String {
        return "$category berwarna ${dominantColor.displayName} menerapkan prinsip $harmonyName. " +
            "Untuk acara ${occasion.label}, warna ini paling serasi dipadukan dengan ${palette[0].name} " +
            "dan ${palette[1].name} agar tampilan tetap proporsional dan tidak bertabrakan."
    }
}
