package com.example.shouzhang.update

data class UpdateMockSpec(
    val tagName: String,
    val target: UpdateTarget,
    val http: UpdateHttp
)

interface UpdateMockProvider {
    fun create(tag: String, failChecksum: Boolean): UpdateMockSpec?
}
