package no.uio.ifi.in2000.team39.model.map.components

object AddressInputValidator {

    fun isPositiveDouble(input: String): Boolean =
        input.toDoubleOrNull()?.let { it > 0 } ?: false

    fun isPositiveInt(input: String): Boolean =
        input.toIntOrNull()?.let { it >= 1 } ?: false

    fun isAngleValid(input: String): Boolean =
        input.toIntOrNull()?.let { it in 0..180 } ?: false

    fun isDirectionValid(input: String): Boolean =
        input.toIntOrNull()?.let { it in 0..359 } ?: false

    fun clampDimension(input: String): String =
        input.toDoubleOrNull()?.coerceAtLeast(0.1)?.toString() ?: ""

    fun clampArea(input: String): String =
        input.toIntOrNull()?.coerceAtLeast(1)?.toString() ?: ""

    fun clampAngle(input: String): String =
        input.toIntOrNull()?.coerceIn(0, 180)?.toString() ?: ""

    fun clampDirection(input: String): String =
        input.toIntOrNull()?.coerceIn(0, 359)?.toString() ?: ""

    fun isDigitsOnly(input: String): Boolean =
        input.all { it.isDigit() }

    fun isDigitsOrDot(input: String): Boolean =
        input.all { it.isDigit() || it == '.' }
}
