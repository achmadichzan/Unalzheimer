package com.achmadichzan.unalzheimer.domain.model

enum class VibrationMode(val label: String, val duration: Long) {
    OFF("Off", 0),
    SHORT("20ms", 20),
    MEDIUM("50ms", 50),
    LONG("100ms", 100)
}