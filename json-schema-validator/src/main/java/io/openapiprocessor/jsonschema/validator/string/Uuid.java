/*
 * Copyright 2022 https://github.com/openapi-processor/openapi-parser
 * PDX-License-Identifier: Apache-2.0
 */

package io.openapiprocessor.jsonschema.validator.string;

import io.openapiprocessor.jsonschema.schema.Format;
import io.openapiprocessor.jsonschema.schema.JsonInstance;
import io.openapiprocessor.jsonschema.schema.JsonSchema;
import io.openapiprocessor.jsonschema.validator.ValidatorSettings;
import io.openapiprocessor.jsonschema.validator.steps.ValidationStep;

import java.util.UUID;

import static io.openapiprocessor.jsonschema.support.Null.nonNull;

public class Uuid {

    private final ValidatorSettings settings;

    public Uuid (ValidatorSettings settings) {
        this.settings = settings;
    }

    public void validate (JsonSchema schema, JsonInstance instance, ValidationStep parentStep) {
        Format format = Format.of (schema.getFormat ());
        if (!supportsFormat(format))
            return;

        UuidStep step = new UuidStep (schema, instance);
        parentStep.add (step);

        if (!shouldValidate (schema)) {
            return;
        }

        String instanceValue = getInstanceValue (instance);
        boolean valid = isUuid (instanceValue);
        if (!valid) {
            step.setInvalid ();
        }

    }

    private boolean shouldValidate (JsonSchema schema) {
        boolean shouldAssert = schema.getContext().getVocabularies().requiresFormatAssertion();
        if (!shouldAssert) {
            shouldAssert = settings.assertFormat();
        }

        return shouldAssert;
    }

    private boolean supportsFormat(Format format) {
        return Format.UUID.equals (format);
    }

    private String getInstanceValue (JsonInstance instance) {
        return nonNull (instance.asString ());
    }

    @SuppressWarnings ("ResultOfMethodCallIgnored")
    private boolean isUuid (String uuid) {
        try {
            if(!hasValidFormat(uuid)) {
                return false;
            }

            UUID.fromString (uuid);
            return true;

        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    // additional format check, UUID does not check size and dash position
    static boolean hasValidFormat(String uuid) {
        if (uuid == null || uuid.length() != 36) {
            return false;
        }

        if (hasValidDashes(uuid)) {
            return false;
        }
        for (int i = 0; i < 36; i++) {
            if (isDashIndex(i)) {
                continue;
            }
            if (!isHexChar(uuid.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private static boolean isHexChar(char c) {
        return (c >= '0' && c <= '9')
            || (c >= 'a' && c <= 'f')
            || (c >= 'A' && c <= 'F');
    }

    private static boolean isDashIndex(int index) {
        return index == 8
            || index == 13
            || index == 18
            || index == 23;
    }

    private static boolean hasValidDashes(String uuid) {
        return uuid.charAt(8) != '-'
            || uuid.charAt(13) != '-'
            || uuid.charAt(18) != '-'
            || uuid.charAt(23) != '-';
    }
}
