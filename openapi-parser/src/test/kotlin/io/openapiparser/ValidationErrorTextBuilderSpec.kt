/*
 * Copyright 2026 https://github.com/openapi-processor/openapi-parser
 * PDX-License-Identifier: Apache-2.0
 */

package io.openapiparser

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class ValidationErrorTextBuilderSpec : StringSpec({

    "creates text with schemaLocation when it is not NULL" {
        val error = ValidationError(
            "/paths/foo",
            "keyword-location",
            "https://example.com/schema.json#/components/schemas/Foo",
            "some error message"
        )

        val builder = ValidationErrorTextBuilder()
        val text = builder.getText(error)

        text shouldBe "some error message at instance /paths/foo (schema #/components/schemas/Foo)"
    }

    "creates text with schemaLocation when it is NULL" {
        val error = ValidationError(
            "/components/schemas/Bar",
            "another error message"
        )

        val builder = ValidationErrorTextBuilder()
        val text = builder.getText(error)

        text shouldBe "another error message at instance /components/schemas/Bar (schema -)"
    }
})
