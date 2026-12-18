package com.example.appcloner.domain.model

enum class CloneStrategyType(val displayTitle: String) {
    REPACKAGE_PIPELINE("مسار إعادة التغليف التجريبي"),
    VIRTUAL_SANDBOX_STUB("مساحة افتراضية معزولة (Stub)")
}
