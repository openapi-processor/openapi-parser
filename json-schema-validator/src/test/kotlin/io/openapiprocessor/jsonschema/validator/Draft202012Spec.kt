/*
 * Copyright 2023 https://github.com/openapi-processor/openapi-parser
 * PDX-License-Identifier: Apache-2.0
 */

package io.openapiprocessor.jsonschema.validator

import io.kotest.core.spec.style.FreeSpec
import io.openapiprocessor.jsonschema.schema.Format
import io.openapiprocessor.jsonschema.validator.support.Exclude
import io.openapiprocessor.jsonschema.validator.support.Settings
import io.openapiprocessor.jsonschema.validator.support.draftSpec

class Draft202012Spec: FreeSpec ({
    val settings = ValidatorSettingsDefaults.draft202012()
    settings.enableFormat()
    settings.enableFormats(*Format.entries.toTypedArray())

    include(
        draftSpec(
        "/suites/JSON-Schema-Test-Suite/tests/draft2020-12",
        settings,
        draft202012Extras)
    )
})

val draft202012Extras = listOf(
    // optional/format not implemented
    Exclude("duration.json"),
    // optional/format not implemented
    Exclude("idn-email.json"),
    // optional/format not implemented
    Exclude("idn-hostname.json"),
    // optional/format not implemented
    Exclude("iri.json"),
    // optional/format not implemented
    Exclude("iri-reference.json"),
    // optional/format not implemented
    Exclude("json-pointer.json"),
    // optional/format not implemented
    Exclude("relative-json-pointer.json"),
    // optional/format not implemented
    Exclude("uri-template.json"),

    // optional/format
    *EXCLUDE_DATE_TIME.toTypedArray(),
    *EXCLUDE_DATE.toTypedArray(),
    *EXCLUDE_HOSTNAME.toTypedArray(),
    *EXCLUDE_TIME.toTypedArray(),

    // optional/ecmascript-regex.json, too many fails to list them
    Exclude("ecmascript-regex.json"),

    // optional/pattern.json
    // JDK doesn't support ECMA-262 / Unicode property names
    Exclude("ASCII letters match"),
    Exclude("Non-ASCII letters match"),
    Exclude("Digits do not match"),

    // optional/patternProperties.json
    // JDK doesn't support ECMA-262 / Unicode property names
    Exclude("Unicode letter property name matches"),
    Exclude("Unicode letter property name matches but value type is incorrect"),
    Exclude("Non-letter property name does not match pattern"),

    Settings("invalid email string is only an annotation by default", disableFormat()),
    Settings("invalid regex string is only an annotation by default", disableFormat()),
    Settings("invalid ipv4 string is only an annotation by default", disableFormat()),
    Settings("invalid ipv6 string is only an annotation by default", disableFormat()),
    Settings("invalid hostname string is only an annotation by default", disableFormat()),
    Settings("invalid idn-hostname string is only an annotation by default", disableFormat()),
    Settings("invalid date string is only an annotation by default", disableFormat()),
    Settings("invalid date-time string is only an annotation by default", disableFormat()),
    Settings("invalid time string is only an annotation by default", disableFormat()),
    Settings("invalid uri string is only an annotation by default", disableFormat()),
    Settings("invalid uri-reference string is only an annotation by default", disableFormat()),
    Settings("invalid uuid string is only an annotation by default", disableFormat())
)

private fun disableFormat() = { s: ValidatorSettings -> s.disableFormat(); s }
