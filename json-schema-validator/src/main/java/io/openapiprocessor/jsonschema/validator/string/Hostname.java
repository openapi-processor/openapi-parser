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
import io.openapiprocessor.jsonschema.validator.support.HostnameValidator;
import io.openapiprocessor.jsonschema.validator.support.HostnameValidatorIcu;
import io.openapiprocessor.jsonschema.validator.support.HostnameValidatorSimple;

import static io.openapiprocessor.jsonschema.support.Null.nonNull;

/**
 * validates hostname. Since Draft4.
 */
public class Hostname {
    private static final int MAX_HOSTNAME_LENGTH = 253;

    private static final HostnameValidator validator = getValidator();
    private final ValidatorSettings settings;

    private static HostnameValidator getValidator() {
        try {
            Class.forName("com.ibm.icu.text.IDNA");
            return new HostnameValidatorIcu();
        } catch (Throwable ignored) {
            return new HostnameValidatorSimple();
        }
    }

    public Hostname (ValidatorSettings settings) {
        this.settings = settings;
    }

    public void validate (JsonSchema schema, JsonInstance instance, ValidationStep parentStep) {
        Format format = Format.of (schema.getFormat ());
        if (!supportsFormat(format))
            return;

        HostnameStep step = new HostnameStep (schema, instance);
        parentStep.add (step);

        if (!shouldValidate (schema))
            return;

        String instanceValue = getInstanceValue (instance);
        boolean valid = isValid (instanceValue);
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

    private static boolean supportsFormat(Format format) {
        return Format.HOSTNAME == format
            || Format.IDN_HOSTNAME == format;
    }

    private String getInstanceValue (JsonInstance instance) {
        return nonNull (instance.asString ());
    }

    private boolean isValid(String hostname) {
        if (hostname == null || hostname.isEmpty()) {
            return false;
        }

        if (hostname.endsWith(".")) {
            return false;
        }

        if (hostname.indexOf('_') >= 0) {
            return false;
        }

        if (hostname.length() > MAX_HOSTNAME_LENGTH) {
            return false;
        }

        return validator.validate(hostname);
    }
}
