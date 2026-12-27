/*
 * Copyright 2021 https://github.com/openapi-processor/openapi-parser
 * PDX-License-Identifier: Apache-2.0
 */

package io.openapiparser

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.types.shouldBeInstanceOf
import io.mockk.mockk
import io.openapiparser.support.ApiBuilder
import io.openapiprocessor.jackson3.JacksonConverter
import io.openapiprocessor.jsonschema.reader.UriReader
import io.openapiprocessor.jsonschema.schema.Bucket
import io.openapiprocessor.jsonschema.schema.DocumentLoader
import io.openapiprocessor.jsonschema.schema.DocumentStore
import io.openapiprocessor.jsonschema.schema.SchemaStore
import io.openapiprocessor.jsonschema.validator.Validator
import io.openapiprocessor.snakeyaml.SnakeYamlConverter
import java.net.URI
import io.openapiparser.model.v30.OpenApi as OpenApi30
import io.openapiparser.model.v31.OpenApi as OpenApi31
import io.openapiparser.model.v32.OpenApi as OpenApi32

class OpenApiResultSpec: StringSpec({

    "should have version 30" {
        val result = OpenApiResult30(mockk<Context>(), Bucket.empty(), DocumentStore())

        result.version shouldBe OpenApiVersion.V30
    }

    "should return api 30" {
        val result = OpenApiResult30(mockk<Context>(), Bucket.empty(), DocumentStore())

        result.getModel(OpenApi30::class.java).shouldBeInstanceOf<OpenApi30>()
    }

    "should throw if model type does not match api version 30" {
        val result = OpenApiResult30(mockk<Context>(), Bucket.empty(), DocumentStore())

        shouldThrow<IllegalArgumentException> {
            result.getModel(OpenApi31::class.java)
        }
    }

    "should have version 31" {
        val result = OpenApiResult31(mockk<Context>(), Bucket.empty(), DocumentStore())

        result.version shouldBe OpenApiVersion.V31
    }

    "should throw if model type does not match api version 31" {
        val result = OpenApiResult31(mockk<Context>(), Bucket.empty(), DocumentStore())

        shouldThrow<IllegalArgumentException> {
            result.getModel(OpenApi30::class.java)
        }
    }

    "should return api 31" {
        val result = OpenApiResult31(mockk<Context>(), Bucket.empty(), DocumentStore())

        result.getModel(OpenApi31::class.java).shouldBeInstanceOf<OpenApi31>()
    }

    "should validate api 30" {
        val parser = ApiBuilder()
            .withApi("""
                openapi: 3.0.3
                bad: property
            """.trimIndent())
            .buildParser()

        val result = parser.parse(URI("file:///openapi.yaml"))

        val schemaStore = SchemaStore(DocumentLoader(UriReader(), JacksonConverter ()))
        schemaStore.registerDraft4()
        val validator = Validator()

        val valid = result.validate(validator, schemaStore)
        valid.shouldBe(false)
    }

    "should validate api 31" {
        val parser = ApiBuilder()
            .withApi("""
                openapi: 3.1.0
                bad: property
            """.trimIndent())
            .buildParser()

        val result = parser.parse(URI("file:///openapi.yaml"))

        val schemaStore = SchemaStore(DocumentLoader(UriReader(), JacksonConverter ()))
        schemaStore.registerDraft202012()
        val validator = Validator()

        val valid = result.validate(validator, schemaStore)
        valid.shouldBe(false)
    }

    "should have version 32" {
        val result = OpenApiResult32(mockk<Context>(), Bucket.empty(), DocumentStore())

        result.version shouldBe OpenApiVersion.V32
    }

    "should return api 32" {
        val result = OpenApiResult32(mockk<Context>(), Bucket.empty(), DocumentStore())

        result.getModel(OpenApi32::class.java).shouldBeInstanceOf<OpenApi32>()
    }

    "should validate api 32" {
        val parser = ApiBuilder()
            .withApi("""
                openapi: 3.2.0
                bad: property
            """.trimIndent())
            .buildParser()

        val result = parser.parse(URI("file:///openapi.yaml"))

        val schemaStore = SchemaStore(DocumentLoader(UriReader(), JacksonConverter ()))
        schemaStore.registerDraft202012()
        val validator = Validator()

        val valid = result.validate(validator, schemaStore)
        valid.shouldBe(false)
        result.validationErrors.shouldNotBeEmpty()
    }

    "should validate valid api 32" {
        val parser = ApiBuilder()
            .withApi("""
                openapi: 3.2.0
                info:
                  title: valid
                  version: 1.0.0
                paths: {}
            """.trimIndent())
            .buildParser()

        val result = parser.parse(URI("file:///openapi.yaml"))

        val schemaStore = SchemaStore(DocumentLoader(UriReader(), JacksonConverter ()))
        schemaStore.registerDraft202012()
        val validator = Validator()

        val valid = result.validate(validator, schemaStore)
        valid.shouldBe(true)
    }

    $$"should detect dangling OpenAPI $ref, 3.0" {
        val store = SchemaStore(DocumentLoader(UriReader(), SnakeYamlConverter()))
        store.registerDraft4()

        val parser = ApiBuilder()
            .withApi($$"""
                openapi: 3.0.4
                info:
                  title: missing $ref,
                  version: '1'
                
                paths:
                  /foo:
                    get:
                      responses:
                        '200':
                          description: ok
                          content:
                            application/json:
                              schema:
                                $ref: '#/components/schemas/Missing'
                
                components:
                  schemas:
                    Bar:
                      type: string
            """.trimIndent())
            .buildParser()

        val result = parser.parse(URI("file:///openapi.yaml"))

        val validator = Validator()
        val valid = result.validate(validator, store)
        valid.shouldBeFalse()

        val errors = result.validationErrors
        errors shouldHaveSize 1
        val error = errors.first()

        error.instanceLocation shouldBe $$"/paths/~1foo/get/responses/200/content/application~1json/schema/$ref"
        error.keywordLocation shouldBe ValidationError.NULL
        error.keywordLocationAbsolute shouldBe ValidationError.NULL
        error.text shouldContain $$"missing $ref target"
    }

    $$"should detect dangling OpenAPI $ref, 3.1" {
        val store = SchemaStore(DocumentLoader(UriReader(), SnakeYamlConverter()))
        store.registerDraft202012()

        val parser = ApiBuilder()
            .withApi($$"""
                openapi: 3.1.2
                info:
                  title: missing $ref,
                  version: '1'
                
                paths:
                  /foo:
                    get:
                      responses:
                        '200':
                          description: ok
                          content:
                            application/json:
                              schema:
                                $ref: '#/components/schemas/Missing'
                
                components:
                  schemas:
                    Other:
                      type: string
            
            """.trimIndent())
            .buildParser()

        val result = parser.parse(URI("file:///openapi.yaml"))

        val validator = Validator()
        val valid = result.validate(validator, store)
        valid.shouldBeFalse()

        val errors = result.validationErrors
        errors shouldHaveSize 1
        val error = errors.first()

        error.instanceLocation shouldBe $$"/paths/~1foo/get/responses/200/content/application~1json/schema/$ref"
        error.keywordLocation shouldBe ValidationError.NULL
        error.keywordLocationAbsolute shouldBe ValidationError.NULL
        error.text shouldContain $$"missing $ref target"
    }

    $$"should detect dangling OpenAPI $ref, 3.2" {
        val store = SchemaStore(DocumentLoader(UriReader(), SnakeYamlConverter()))
        store.registerDraft202012()

        val parser = ApiBuilder()
            .withApi($$"""
                openapi: 3.2.1
                info:
                  title: missing $ref,
                  version: '1'
                
                paths:
                  /foo:
                    get:
                      responses:
                        '200':
                          description: ok
                          content:
                            application/json:
                              schema:
                                $ref: '#/components/schemas/Missing'
                
                components:
                  schemas:
                    Bar: 
                      type: string
            """.trimIndent())
            .buildParser()

        val result = parser.parse(URI("file:///openapi.yaml"))

        val validator = Validator()
        val valid = result.validate(validator, store)
        valid.shouldBeFalse()

        val errors = result.validationErrors
        errors shouldHaveSize 1
        val error = errors.first()

        error.instanceLocation shouldBe $$"/paths/~1foo/get/responses/200/content/application~1json/schema/$ref"
        error.keywordLocation shouldBe ValidationError.NULL
        error.keywordLocationAbsolute shouldBe ValidationError.NULL
        error.text shouldContain $$"missing $ref target"
    }
})
