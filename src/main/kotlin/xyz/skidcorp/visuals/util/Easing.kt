package xyz.skidcorp.visuals.util

object Easing {
    fun apply(kind: Int, progress: Float): Float {
        val t = progress.coerceIn(0f, 1f)
        val left = 1f - t
        return when (kind) {
            1 -> t
            2 -> 1f - 2.70158f * left * left * left + 1.70158f * left * left
            else -> 1f - left * left * left
        }
    }

    /** Fades in, holds and fades out again. All times are in the same unit. Zero once it is over. */
    fun envelope(age: Float, fadeIn: Float, hold: Float, fadeOut: Float): Float = when {
        age < 0f -> 0f
        age < fadeIn -> age / fadeIn
        age < fadeIn + hold -> 1f
        else -> (1f - (age - fadeIn - hold) / fadeOut).coerceAtLeast(0f)
    }
}
