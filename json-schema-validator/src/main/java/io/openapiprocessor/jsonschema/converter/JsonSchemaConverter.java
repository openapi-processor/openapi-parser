/*
 * Copyright 2021 https://github.com/openapi-processor/openapi-parser
 * PDX-License-Identifier: Apache-2.0
 */

package io.openapiprocessor.jsonschema.converter;

import io.openapiprocessor.jsonschema.schema.*;
import io.openapiprocessor.jsonschema.support.Types;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.Map;

/**
 * converts the property {@code value} to a {@link JsonSchema}. When {@code resolveId} is true, the context is the
 * {@code parentContext} or a new context if the schema has an {@code id}; otherwise {@code parentContext} is used as
 * the final context.
 */
public class JsonSchemaConverter implements PropertyConverter<JsonSchema> {
    private final JsonSchemaContext parentContext;
    private final boolean resolveId;

    public JsonSchemaConverter (JsonSchemaContext parentContext) {
        this (parentContext, true);
    }

    private JsonSchemaConverter (JsonSchemaContext parentContext, boolean resolveId) {
        this.parentContext = parentContext;
        this.resolveId = resolveId;
    }

    public static JsonSchemaConverter forRef (JsonSchemaContext refContext) {
        return new JsonSchemaConverter (refContext, false);
    }

    @Override
    public @Nullable JsonSchema convert (String name, @Nullable Object value, String location) {
        if (value == null)
            return null;

        if (Types.isBoolean (value)) {
            return new JsonSchemaBoolean(JsonPointer.from(location), (Boolean) value, parentContext);
        }

        if (Types.isObject (value)) {
            Map<String, @Nullable Object> props = Types.asObject (value);
            var context = resolveId ? parentContext.withId (props) : parentContext;
            return new JsonSchemaObject (JsonPointer.from (location), props, context);
        }

        throw new TypeMismatchException (location, JsonSchema.class);
    }
}
