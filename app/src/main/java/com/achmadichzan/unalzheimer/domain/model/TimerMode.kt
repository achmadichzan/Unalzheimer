package com.achmadichzan.unalzheimer.domain.model

enum class TimerMode(val label: String, val seconds: Int) {
    OFF("Off", 0),
    S3("3s", 3),
    S5("5s", 5),
    S10("10s", 10)
}