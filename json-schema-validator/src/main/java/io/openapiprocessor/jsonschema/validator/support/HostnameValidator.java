/*
 * Copyright 2026 https://github.com/openapi-processor/openapi-parser
 * PDX-License-Identifier: Apache-2.0
 */

package io.openapiprocessor.jsonschema.validator.support;

public interface HostnameValidator {

    boolean validate(String hostname);
}
