package com.achmadichzan.unalzheimer.domain.model

data class MemoryCard(
    val id: Int,
    val value: Int,
    var isVisible: Boolean = true,
    var isSolved: Boolean = false
)