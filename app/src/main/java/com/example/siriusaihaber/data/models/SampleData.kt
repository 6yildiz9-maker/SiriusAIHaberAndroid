package com.example.siriusaihaber.data.models

import java.util.Date

object SampleData {
    val categories = listOf(
        Category("1", "Siyaset", "🏛", "#1A73E8", 124),
        Category("2", "Spor", "⚽", "#16A34A", 89),
        Category("3", "Ekonomi", "💰", "#CA8A04", 67),
        Category("4", "Dünya", "🌍", "#2563EB", 156),
        Category("5", "Bilim", "🔬", "#9333EA", 45),
        Category("6", "Kültür", "🎭", "#DB2777", 72),
        Category("7", "Teknoloji", "💻", "#0891B2", 98),
        Category("8", "Sağlık", "🏥", "#DC2626", 53)
    )

    val newsList = List(10) { index ->
        News(
            id = "$index",
            title = listOf(
                "AI Dünyasında Devrim: Yeni Dil Modelleri",
                "Merkez Bankası faiz kararını açıkladı",
                "Galatasaray Şampiyonlar Ligi'nde tur atladı",
                "Uzay Turizminde Yeni Milat",
                "İstanbul'da trafik yoğunluğu yüzde 80'e ulaştı"
            )[index % 5],
            summary = "Yapay zeka teknolojileri ve küresel ekonomi gündemi sarsmaya devam ediyor. Uzmanlar yeni gelişmeleri değerlendirdi.",
            content = "Detaylı haber içeriği burada yer alacak. Bu bir örnek içeriktir ve Sirius AI Haber uygulamasının modern arayüzünü test etmek için kullanılmaktadır.\n\n" +
                    "Gelişmelerin detayları şöyle:\n" +
                    "• İlk madde ve detaylı açıklaması.\n" +
                    "• İkinci önemli nokta.\n" +
                    "• Üçüncü stratejik adım.\n\n" +
                    "Gelecekte bizi nelerin beklediği merak konusu olmaya devam ediyor.",
            imageUrl = "https://picsum.photos/800/600?random=$index",
            source = listOf("Tekno Haber", "Ekonomi Gündem", "Spor Dünyası", "Bilim Arşivi", "Şehir Haberleri")[index % 5],
            author = "Ahmet Yılmaz",
            category = categories[index % categories.size],
            isLive = index == 0,
            publishedAt = Date(System.currentTimeMillis() - (index * 3600000)),
            readTime = 3 + index,
            isBookmarked = index % 3 == 0,
            tags = listOf("Gündem", "SıcakGelişme", "Analiz"),
            viewCount = 1200 + (index * 450)
        )
    }
}
