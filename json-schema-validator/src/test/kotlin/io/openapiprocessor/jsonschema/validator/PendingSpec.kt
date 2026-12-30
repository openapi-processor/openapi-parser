/*
 * Copyright 2022 https://github.com/openapi-processor/openapi-parser
 * PDX-License-Identifier: Apache-2.0
 */

package io.openapiprocessor.jsonschema.validator

import io.kotest.core.annotation.Ignored
import io.kotest.core.spec.style.FreeSpec
import io.openapiprocessor.jsonschema.schema.Format
import io.openapiprocessor.jsonschema.schema.SchemaVersion
import io.openapiprocessor.jsonschema.validator.support.draftSpec
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.writeText

@Ignored
class PendingSpec : FreeSpec({

    val manifest = Path.of("build/resources/test/suites/JSON-Schema-Test-Suite.txt")
    Files.createDirectories(manifest.parent)

    manifest.writeText("/suites/pending/pending.json\n")

//    val settings = ValidatorSettingsDefaults.draft4()
//    val settings = ValidatorSettingsDefaults.draft7()
//    val settings = ValidatorSettingsDefaults.draft201909()
    val settings = ValidatorSettingsDefaults.draft202012()
    settings.enableFormats(*Format.entries.toTypedArray())
//    settings.version = SchemaVersion.Draft4
//    settings.version = SchemaVersion.Draft6
//    settings.version = SchemaVersion.Draft7
//    settings.version = SchemaVersion.Draft201909
    settings.version = SchemaVersion.Draft202012

    include(
        draftSpec(
        "/suites/pending",
        settings,
//        draft4Extras
//        draft6Extras
//        draft7Extras
//        draft201909Extras
        draft202012Extras
    )
    )
})
