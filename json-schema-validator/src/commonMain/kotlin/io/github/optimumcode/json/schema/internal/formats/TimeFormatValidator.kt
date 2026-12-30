package io.github.optimumcode.json.schema.internal.formats

import io.github.optimumcode.json.schema.FormatValidationResult
import io.github.optimumcode.json.schema.FormatValidator
import kotlin.text.RegexOption.IGNORE_CASE

internal object TimeFormatValidator : AbstractStringFormatValidator() {
  //language=RegExp
  private const val REQUIRED_TIME_PART = "(?<hours>\\d{2}):(?<minutes>\\d{2}):(?<seconds>\\d{2})"

  //language=RegExp
  private const val OFFSET_PART = "((Z)|((?<offsetSign>[+-])(?<offsetHours>\\d{2}):(?<offsetMinutes>\\d{2})))"
  private val timeRegex = Regex("$REQUIRED_TIME_PART(\\.\\d+)?$OFFSET_PART", IGNORE_CASE)

  override fun validate(value: String): FormatValidationResult {
    val result = timeRegex.matchEntire(value) ?: return FormatValidator.Invalid()
    val validTimeFormat = isValidFormat(result)

    return if (validTimeFormat) {
      FormatValidator.Valid()
    } else {
      FormatValidator.Invalid()
    }
  }

  @Suppress("detekt:MagicNumber")
  private fun isValidFormat(result: MatchResult): Boolean {
    val hours = result.groups["hours"]!!.value.toInt()
    val minutes = result.groups["minutes"]!!.value.toInt()
    val seconds = result.groups["seconds"]!!.value.toInt()

    val offsetSign = result.groups["offsetSign"]?.value?.let { if (it == "+") 1 else -1 } ?: 0
    val offsetHours = result.groups["offsetHours"]?.value?.toInt() ?: 0
    val offsetMinutes = result.groups["offsetMinutes"]?.value?.toInt() ?: 0

    val validTime = hours in 0..23 && minutes in 0..59
    val validOffset = offsetHours in 0..23 && offsetMinutes in 0..59
    if (!validTime || !validOffset) {
      return false
    }
    if (seconds != 60) return seconds in 0..59

    val offset = offsetSign * (offsetHours * 60 + offsetMinutes)
    val utcMinutes = (hours * 60 + minutes - offset).mod(24 * 60)
    return utcMinutes == 23 * 60 + 59
  }
}