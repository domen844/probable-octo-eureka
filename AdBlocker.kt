package com.example.adbrowser

object AdBlocker {

    // Чёрный список рекламных доменов (можно пополнять или грузить hosts-файл)
    private val adDomains = setOf(
        "doubleclick.net", "googlesyndication.com", "googleadservices.com",
        "adnxs.com", "adsrvr.org", "criteo.com", "taboola.com",
        "outbrain.com", "scorecardresearch.com", "moatads.com",
        "an.yandex.ru", "mc.yandex.ru", "adfox.ru", "mediametrics.ru",
        "amung.us", "ads.adfox.ru", "top-fwz1.mail.ru", "counter.rambler.ru"
    )

    // Пустой ответ вместо рекламы
    private val emptyResponse: WebResourceResponse by lazy {
        WebResourceResponse("text/plain", "utf-8", java.io.ByteArrayInputStream(ByteArray(0)))
    }

    fun shouldBlock(url: String): Boolean {
        val host = try {
            java.net.URI(url).host?.lowercase() ?: return false
        } catch (e: Exception) {
            return false
        }
        return adDomains.any { host == it || host.endsWith(".$it") }
    }

    fun blockedResponse(): WebResourceResponse = emptyResponse
}
