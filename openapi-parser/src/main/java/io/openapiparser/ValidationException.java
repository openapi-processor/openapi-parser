/*
 * Copyright 2026 https://github.com/openapi-processor/openapi-parser
 * PDX-License-Identifier: Apache-2.0
 */

package io.openapiparser;

import java.net.URI;

public class ValidationException extends RuntimeException {
    public ValidationException(Exception e) {
        super("failed to validate OpenAPI description", e);
    }

    public ValidationException(URI documentUri, Exception e) {
        super(String.format("failed to validate OpenAPI description %s", documentUri) , e);
    }
}
