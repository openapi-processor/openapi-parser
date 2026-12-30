/*
 * Copyright 2026 https://github.com/openapi-processor/openapi-parser
 * PDX-License-Identifier: Apache-2.0
 */

package io.openapiprocessor.jsonschema.validator

import io.openapiprocessor.jsonschema.validator.support.Exclude

// optional/format/date-time.json
val EXCLUDE_DATE_TIME = listOf(
    // leap seconds are not supported by JDK
    // Draft4, Draft6, Draft7, 201909, 202012
    Exclude("a valid date-time with a leap second, UTC"),
    Exclude("a valid date-time with a leap second, with minus offset"),

    // additional fraction is not supported by JDK
    // Draft4, Draft6, Draft7, 201909, 202012
    Exclude("a second fraction of fifteen nines is valid"),

    // missing seconds are accepted by JDK
    // Draft4, Draft6, Draft7, 201909, 202012
    Exclude("an invalid date-time string without seconds"),

    // bad second fraction is accepted by JDK
    // Draft6, Draft7, 201909, 202012
    Exclude("a second fraction with no digits")
)

// optional/format/date.json
val EXCLUDE_DATE = listOf(
    // trailing Z is accepted by JDK
    // Draft7, 201909, 202012
    Exclude("invalid: trailing Z after full-date")
)

// optional/format/time.json
val EXCLUDE_TIME = listOf(
    // leap seconds are not supported by JDK
    // Draft7, 201909, 202012
    Exclude("a valid time string with leap second, Zulu"),
    Exclude("valid leap second, zero time-offset"),
    Exclude("valid leap second, positive time-offset"),
    Exclude("valid leap second, large positive time-offset"),
    Exclude("valid leap second, negative time-offset"),
    Exclude("valid leap second, large negative time-offset"),

    // additional fraction is not supported by JDK
    // Draft7, 201909, 202012
    Exclude("a valid time string with a 15 digit second fraction"),

    // partial time is accepted by JDK
    // Draft7, 201909, 202012
    Exclude("partial-time requires the seconds component")
)

// optional/format/hostname.json
val EXCLUDE_HOSTNAME = listOf(
    // accepted by icu
    // Draft4, Draft6, Draft7, 201909
    Exclude("IDN label separator"),

    // Draft7, 201909, 202012
    Exclude("contains illegal char U+302E Hangul single dot tone mark"),
    Exclude("Exceptions that are DISALLOWED, right-to-left chars"),
    Exclude("Exceptions that are DISALLOWED, left-to-right chars"),

    // Draft4, Draft6, Draft7, 201909, 202012
    Exclude("invalid non-ASCII KELVIN SIGN (U+212A)"),

    // Draft4, Draft6
    Exclude("hostname with consecutive hyphens (RFC1123)")
)

// optional/format/idn-hostname.json
val EXCLUDE_IDN_HOSTNAME = listOf(
    // accepted by icu
    // Draft7, 201909, 202012
    Exclude("A-label that decodes to a disallowed code point is invalid"),
    Exclude("trailing ideographic full stop"),
    Exclude("trailing fullwidth full stop"),
    Exclude("trailing halfwidth ideographic full stop"),
)