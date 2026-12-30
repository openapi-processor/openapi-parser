/*
 * Copyright 2021 https://github.com/openapi-processor/openapi-parser
 * PDX-License-Identifier: Apache-2.0
 */

package io.openapiprocessor.jsonschema.schema;

import org.checkerframework.checker.nullness.qual.*;

import java.net.URI;
import java.util.*;

public interface JsonSchema {

    JsonSchemaContext getContext();
    JsonPointer getLocation ();

    /**
     * value if the schema is a {@link JsonSchemaBoolean}.
     *
     * @return true or false
     */
    // @JsonSchemaBooleanOnly
    default boolean getBoolean () {
        throw new NotImplementedException ();
    }

    // @JsonSchemaBooleanOnly
    default boolean isTrue () {
        throw new NotImplementedException ();
    }

    // @JsonSchemaBooleanOnly
    default boolean isFalse () {
        throw new NotImplementedException ();
    }

    default boolean isRef () {
        return false;
    }

    default @Nullable URI getRef () {
        throw new NotImplementedException ();
    }

    default @Nullable String getAnchor () {
        throw new NotImplementedException ();
    }

    default boolean isDynamicRef () {
        return false;
    }

    default @Nullable URI getDynamicRef () {
        throw new NotImplementedException ();
    }

    default @Nullable String getDynamicAnchor () {
        return null;
    }

    default JsonSchema getRefSchema () {
        throw new NotImplementedException ();
    }

    default JsonSchema getRefSchema (@Nullable URI scope) {
        throw new NotImplementedException ();
    }

    default @Nullable URI getMetaSchema () {
        return null;
    }

    default @Nullable JsonSchema getMetaSchemaSchema() {
        return null;
    }

    default @Nullable Vocabularies getVocabulary () {
        return null;
    }

    default @Nullable URI getId () {
        return null;
    }

    default @Nullable Number getMultipleOf () {
        return null;
    }

    default @Nullable Number getMaximum () {
        return null;
    }

    default Boolean getExclusiveMaximumB () {
        return false; // default false (draft4)
    }

    default @Nullable Number getExclusiveMaximum () {
        return null;
    }

    default @Nullable Number getMinimum () {
        return null;
    }

    default Boolean getExclusiveMinimumB () {
        return false;  // default false (draft4)
    }

    default @Nullable Number getExclusiveMinimum () {
        return null;
    }

    default @Nullable Integer getMaxLength () {
        return null;
    }

    default @Nullable Integer getMinLength () {
        return null;
    }

    default @Nullable String getPattern () {
        return null;
    }

    default Collection<JsonSchema> getPrefixItems () {
        return List.of();
    }

    default JsonSchemas getItems () {
        return new JsonSchemas ();
    }

    default JsonSchemas getAdditionalItems () {
        return new JsonSchemas ();
    }

    default @Nullable JsonSchema getUnevaluatedItems () {
        return null;
    }

    default @Nullable Integer getMaxItems () {
        return null;
    }

    default @Nullable Integer getMinItems () {
        return null;
    }

    default @Nullable Boolean isUniqueItems () {
        return null;
    }

    default @Nullable JsonSchema getContains () {
        return null;
    }

    default @Nullable Integer getMinContains () {
        return null;
    }

    default @Nullable Integer getMaxContains () {
        return null;
    }

    default @Nullable Integer getMaxProperties () {
        return null;
    }

    default @Nullable Integer getMinProperties () {
        return null;
    }

    default @Nullable Collection<String> getRequired () {
        return null;
    }

    default Map<String, JsonSchema> getProperties () {
        return Map.of();
    }

    default Map<String, JsonSchema> getPatternProperties () {
        return Map.of();
    }

    default @Nullable JsonSchema getAdditionalProperties () {
        return null;
    }

    default @Nullable JsonSchema getUnevaluatedProperties () { return null; }

    default @Nullable Map<String, JsonDependency> getDependencies () {
        return null;
    }

    default @Nullable Map<String, JsonSchema> getDependentSchemas () {
        return null;
    }

    default @Nullable Map<String, Set<String>> getDependentRequired () {
        return null;
    }

    default @Nullable JsonSchema getPropertyNames () {
        return null;
    }

    default @Nullable JsonSchema getJsonSchema (String propName) {
        return null;
    }

    default boolean hasEnum () {
        return false;
    }

    default Collection<JsonInstance> getEnum () {
        return List.of();
    }

    default @Nullable JsonInstance getConst () {
        return null;
    }

    default Collection<String> getType () {
        return List.of();
    }

    default Collection<JsonSchema> getAllOf () {
        return List.of();
    }

    default Collection<JsonSchema> getAnyOf () {
        return List.of();
    }

    default Collection<JsonSchema> getOneOf () {
        return List.of();
    }

    default @Nullable JsonSchema getNot () {
        return null;
    }

    default @Nullable String getFormat () {
        return null;
    }

    default @Nullable JsonSchema getIf () {
        return null;
    }

    default @Nullable JsonSchema getThen () {
        return null;
    }

    default @Nullable JsonSchema getElse () {
        return null;
    }
}
