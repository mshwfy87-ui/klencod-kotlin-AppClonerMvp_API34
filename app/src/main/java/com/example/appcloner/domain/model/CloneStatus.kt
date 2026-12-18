package com.example.appcloner.domain.model

enum class CloneStatus(val label: String) {
    PENDING("قيد الانتظار"),
    RUNNING("جاري التنفيذ"),
    COMPLETED("مكتمل"),
    FAILED("فشل"),
    CANCELLED("ملغى")
}
