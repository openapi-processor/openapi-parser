/*
 * Copyright 2023 https://github.com/openapi-processor/openapi-parser
 * PDX-License-Identifier: Apache-2.0
 */

package io.openapiparser;

import org.checkerframework.checker.nullness.qual.Nullable;

public class ValidationError {
    public static final String NULL = "-";

    private final String instanceLocation;
    private final @Nullable String keywordLocation;
    private final @Nullable String keywordLocationAbsolute;

    private final String text;

    public ValidationError (
        String instanceLocation,
        @Nullable String keywordLocation,
        @Nullable String keywordLocationAbsolute,
        String text
    ) {
        this.instanceLocation = instanceLocation;
        this.keywordLocation = keywordLocation;
        this.keywordLocationAbsolute = keywordLocationAbsolute;
        this.text = text;
    }

    public ValidationError (
        String instanceLocation,
        String text
    ) {
        this(instanceLocation, null, null, text);
    }

    public String getInstanceLocation () {
        return instanceLocation;
    }

    public String getKeywordLocation () {
        return keywordLocation == null ? NULL : keywordLocation;
    }

    public String getKeywordLocationAbsolute () {
        return keywordLocationAbsolute == null ? NULL : keywordLocationAbsolute;
    }

    public String getText () {
        return text;
    }
}
