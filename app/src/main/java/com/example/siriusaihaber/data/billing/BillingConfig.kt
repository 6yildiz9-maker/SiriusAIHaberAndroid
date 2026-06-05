package com.example.siriusaihaber.data.billing

object BillingConfig {
    /*
     * Play Console'da uygulama ici urunler acildiginda bu listeye gercek
     * consumable product ID'leri eklenmeli. Liste bosken billing kapali kalir
     * ve UI sadece hazirlik durumunu gosterir.
     */
    val supportProductIds: List<String> = emptyList()

    val placeholderPackages = listOf(
        SupportPackage(
            productId = "support_bronze",
            title = "Bronz Destek",
            description = "Sirius AI Haber'in gelisimine kucuk ama anlamli bir katkı.",
            formattedPrice = "Yakında",
            accentLabel = "Başlangıç"
        ),
        SupportPackage(
            productId = "support_silver",
            title = "Gümüş Destek",
            description = "Reklamsız, daha güçlü ve sürdürülebilir haber deneyimine destek.",
            formattedPrice = "Yakında",
            accentLabel = "Popüler"
        ),
        SupportPackage(
            productId = "support_gold",
            title = "Altın Destek",
            description = "Bağımsız geliştirmeye en yüksek tek seferlik katkı seçeneği.",
            formattedPrice = "Yakında",
            accentLabel = "Premium"
        )
    )
}
