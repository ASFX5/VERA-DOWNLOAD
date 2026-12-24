package com.media.downloader.core

import java.util.Base64

/**
 * Endereço montado em partes para não ficar em texto claro no APK nem na interface.
 * Não é criptografia forte; serve para evitar exposição acidental.
 */
object Feedback {
    private val chunks = listOf(
        "c3VwcG8=",
        "cnRAc28=",
        "bHV4bWE=",
        "cnQuY28=",
        "bQ=="
    )

    fun recipient(): String = chunks.joinToString("") { chunk ->
        String(Base64.getDecoder().decode(chunk), Charsets.UTF_8)
    }
}
