/*
 * Copyright 2023 https://github.com/openapi-processor/openapi-parser
 * PDX-License-Identifier: Apache-2.0
 */

package io.openapiprocessor.jsonschema.validator.support

import io.kotest.core.spec.style.StringSpec
import io.kotest.data.blocking.forAll
import io.kotest.data.row
import io.kotest.matchers.shouldBe

class EmailValidatorSpec : StringSpec({

    forAll(
        row("joe.bloggs@example.com", "a valid e-mail address", true),
        row("\"joe@bloggs\"@example.com", "a quoted string with a @ in the local part", true),
        row("\"\\\"\"@iana.org", "a quoted string with an escaped double quote", true),
        row("\"\\\\\"@iana.org", "a quoted string with an escaped backslash", true),
        row("\"\\\\\\\"\"@iana.org", "a quoted string with an escaped backslash and double quote", true),
        row("\"\\\"@iana.org", "a quoted string with an unescaped trailing backslash", false),
        row("\"\\\\\"\"@iana.org", "a quoted string with an unescaped double quote after escaped backslash", false)
    ) { email, description, valid  ->
        "<$email> - $description" {
            EmailValidator(email).validate().shouldBe(valid)
        }
    }

})
