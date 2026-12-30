/*
 * Copyright 2021 https://github.com/openapi-processor/openapi-parser
 * PDX-License-Identifier: Apache-2.0
 */

package io.openapiprocessor.jsonschema.validator

import io.kotest.core.spec.style.FreeSpec
import io.openapiprocessor.jsonschema.validator.support.Exclude
import io.openapiprocessor.jsonschema.validator.support.draftSpec

class Draft7Spec : FreeSpec({
    include(
        draftSpec(
            "/suites/JSON-Schema-Test-Suite/tests/draft7",
            ValidatorSettingsDefaults.draft7(),
            draft7Extras)
    )
})

val draft7Extras = listOf(
    // optional/format/idn-email.json not implemented
    Exclude("idn-email.json"),

    // optional/format/idn-hostname.json
    // accepted by icu
    Exclude("trailing ideographic full stop"),
    Exclude("trailing fullwidth full stop"),
    Exclude("trailing halfwidth ideographic full stop"),
    Exclude("A-label that decodes to a disallowed code point is invalid"),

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

    // optional/content.json, not implemented
    Exclude("content.json"),
    // optional/ecmascript-regex.json, too many fails to list them
    Exclude("ecmascript-regex.json"),

)
