/*
 * Copyright 2026 https://github.com/openapi-processor/openapi-parser
 * PDX-License-Identifier: Apache-2.0
 */

package io.openapiparser;

import io.openapiprocessor.jsonschema.schema.JsonPointer;

public class BundleError {
    private final String message;
    private final JsonPointer location;

    BundleError(String message, JsonPointer location) {
        this.message = message;
        this.location = location;
    }

    public String getMessage() {
        return message;
    }

    public JsonPointer getLocation() {
        return location;
    }
}
