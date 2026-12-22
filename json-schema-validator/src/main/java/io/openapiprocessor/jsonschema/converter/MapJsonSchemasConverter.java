/*
 * Copyright 2022 https://github.com/openapi-processor/openapi-parser
 * PDX-License-Identifier: Apache-2.0
 */

package io.openapiprocessor.jsonschema.converter;

import io.openapiprocessor.jsonschema.schema.JsonPointer;
import io.openapiprocessor.jsonschema.schema.JsonSchema;
import io.openapiprocessor.jsonschema.schema.JsonSchemaContext;
import io.openapiprocessor.jsonschema.support.Types;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import static io.openapiprocessor.jsonschema.support.Null.nonNull;

/**
 * get a map of {@link String} to {@link JsonSchema}.
 */
public class MapJsonSchemasConverter implements PropertyConverter<Map<String, JsonSchema>> {
    private final JsonSchemaConverter schemaConverter;

    public MapJsonSchemasConverter (JsonSchemaContext parentContext) {
        this.schemaConverter = new JsonSchemaConverter (parentContext);
    }

    @Override
    public @Nullable Map<String, JsonSchema> convert (String name, @Nullable Object value, String location) {
        Map<String, @Nullable Object> objects = Types.convertMapOrNull (location, value);
        if (objects == null)
            return null;

        JsonPointer parentLocation = JsonPointer.from (location);

        Map<String, JsonSchema> result = new LinkedHashMap<> ();
        objects.forEach ((propKey, propValue) -> {
            String propLocation = parentLocation.getJsonPointer (propKey);
            result.put (propKey, nonNull (schemaConverter.convert (name, propValue, propLocation)));
        });

        return Collections.unmodifiableMap (result);
    }
}
