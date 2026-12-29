package cz.banger.fit.domain

/** Technical scaffold only; no personal data or health logic. */
enum class BuildStage(
    val allowsPersonalData: Boolean,
) {
    FOUNDATION(false),
    TECHNICAL_VALIDATION(false),
}
