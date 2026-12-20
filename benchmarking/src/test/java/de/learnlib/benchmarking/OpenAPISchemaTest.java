/* Copyright (C) 2013-2026 TU Dortmund University
 * This file is part of LearnLib <https://learnlib.de>.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package de.learnlib.benchmarking;

import java.lang.annotation.Annotation;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import io.github.classgraph.ClassGraph;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.parser.OpenAPIV3Parser;
import org.testng.Assert;
import org.testng.annotations.Test;

public class OpenAPISchemaTest {

    private static final String COMPONENT_REF_PREFIX = "#/components/schemas/";
    private static final List<String> PACKAGES =
            Arrays.asList("de.learnlib.benchmarking.dto", "net.automatalib.serialization.json.model");

    @Test
    void testNonNullnessOfDTOs() throws ClassNotFoundException {
        final var url = ServerLifecycleListener.getClient().request().path("openapi.json").url();
        final var result = new OpenAPIV3Parser().readLocation(url, null, null);
        final var openAPI = result.getOpenAPI();

        Assert.assertNotNull(openAPI, "Failed to parse spec: " + result.getMessages());

        final var schemas = openAPI.getComponents().getSchemas();
        Assert.assertNotNull(schemas, "No schemas found in components");

        final var schemaToJavaClass = collectSchemasToJavaClassMapping(schemas, PACKAGES);

        final var violations = new ArrayList<String>();
        final var visitedSchemas = new HashSet<String>();

        for (var entry : schemaToJavaClass.entrySet()) {
            final var schemaName = entry.getKey();
            final var javaClass = entry.getValue();
            validateSchemaRecursively(schemaName,
                                      schemas.get(schemaName),
                                      javaClass,
                                      schemas,
                                      schemaToJavaClass,
                                      visitedSchemas,
                                      violations);
        }

        Assert.assertTrue(violations.isEmpty(), "required/nullable mismatches found: " + violations);
    }

    private Map<String, Class<?>> collectSchemasToJavaClassMapping(Map<String, Schema> schemas,
                                                                   Collection<String> packages)
            throws ClassNotFoundException {
        final var result = new HashMap<String, Class<?>>();

        for (String p : packages) {
            final var mapping = mapSchemasToJavaClasses(p, schemas);
            Assert.assertFalse(mapping.isEmpty(), "No matching OpenAPI schemas found for package: " + p);
            result.putAll(mapping);
        }

        return result;
    }

    private Map<String, Class<?>> mapSchemasToJavaClasses(String basePackage, Map<String, Schema> allSchemas)
            throws ClassNotFoundException {
        final var mapping = new LinkedHashMap<String, Class<?>>();

        try (var scanResult = new ClassGraph().acceptPackages(basePackage)
                                              .enableClasspath()
                                              .enableNonSystemModules()
                                              .enableClassInfo()
                                              .scan()) {

            for (var classInfo : scanResult.getAllClasses()) {
                if (classInfo.isInterface() || classInfo.isAbstract() || classInfo.isAnonymousClass()) {
                    continue;
                }
                final var schemaName = classInfo.getSimpleName();
                if (allSchemas.containsKey(schemaName)) {
                    mapping.put(schemaName, Class.forName(classInfo.getName()));
                }
            }
        }
        return mapping;
    }

    private void validateSchemaRecursively(String path,
                                           Schema<?> schema,
                                           Class<?> currentJavaClass,
                                           Map<String, Schema> allSchemas,
                                           Map<String, Class<?>> schemaToJavaClass,
                                           Set<String> visitedSchemas,
                                           List<String> violations) {

        if (schema == null) {
            return;
        }

        // 1. Resolve $ref and switch context to the referenced Java class
        if (schema.get$ref() != null) {
            final var refName = extractSchemaName(schema.get$ref());
            final var targetSchema = allSchemas.get(refName);
            if (targetSchema == null) {
                violations.add(path + " -> Unresolved $ref: " + schema.get$ref());
                return;
            }
            if (!visitedSchemas.add(refName)) {
                return;
            }
            final var targetJavaClass = schemaToJavaClass.get(refName);
            if (targetJavaClass != null) { // only care for our specified classes/packages
                validateSchemaRecursively(path + " (" + refName + ")",
                                          targetSchema,
                                          targetJavaClass,
                                          allSchemas,
                                          schemaToJavaClass,
                                          visitedSchemas,
                                          violations);
            }
            return;
        }

        // 2. Handle composition (allOf, oneOf, anyOf)
        if (schema.getAllOf() != null) {
            schema.getAllOf()
                  .forEach(sub -> validateSchemaRecursively(path,
                                                            sub,
                                                            currentJavaClass,
                                                            allSchemas,
                                                            schemaToJavaClass,
                                                            visitedSchemas,
                                                            violations));
        }
        if (schema.getOneOf() != null) {
            schema.getOneOf()
                  .forEach(sub -> validateSchemaRecursively(path,
                                                            sub,
                                                            currentJavaClass,
                                                            allSchemas,
                                                            schemaToJavaClass,
                                                            visitedSchemas,
                                                            violations));
        }
        if (schema.getAnyOf() != null) {
            schema.getAnyOf()
                  .forEach(sub -> validateSchemaRecursively(path,
                                                            sub,
                                                            currentJavaClass,
                                                            allSchemas,
                                                            schemaToJavaClass,
                                                            visitedSchemas,
                                                            violations));
        }

        // 3. Handle arrays
        if (schema.getItems() != null) {
            validateSchemaRecursively(path + "[]",
                                      schema.getItems(),
                                      null,
                                      allSchemas,
                                      schemaToJavaClass,
                                      visitedSchemas,
                                      violations);
        }

        // 4. Validate object properties against Java field annotations
        final var properties = schema.getProperties();
        if (properties != null && !properties.isEmpty()) {
            final var requiredList = schema.getRequired() != null ? schema.getRequired() : Collections.emptyList();

            for (var entry : properties.entrySet()) {
                var propName = entry.getKey();
                final var propSchema = entry.getValue();
                final var propPath = path + "." + propName;

                final var isJavaOptional = isFieldNullableInJava(currentJavaClass, propName);
                final var isOpenApiNullable = isSchemaNullable(propSchema, allSchemas);
                final var isRequired = requiredList.contains(propName);

                if (isJavaOptional) {
                    // Optional: Enforce that @Nullable Java fields are NOT marked required in OpenAPI
                    if (isRequired && !isOpenApiNullable) {
                        violations.add(propPath +
                                       " is @Nullable in Java, so it must not be non-nullable 'required' in OpenAPI");
                    }
                } else {
                    // Non-nullable Java fields MUST be required and NOT nullable in OpenAPI
                    if (!isRequired) {
                        violations.add(propPath + " is non-nullable in Java, so it must be in 'required'");
                    }
                    if (isOpenApiNullable) {
                        violations.add(propPath + " is non-nullable in Java, so it must not have 'nullable: true'");
                    }
                }

                // Recurse into nested objects/arrays
                validateSchemaRecursively(propPath,
                                          propSchema,
                                          null,
                                          allSchemas,
                                          schemaToJavaClass,
                                          visitedSchemas,
                                          violations);
            }
        }
    }

    /**
     * Checks standard classes (including superclasses) and Java Records for any @Nullable annotation. Supports both
     * field-level annotations and Java 8+ TYPE_USE annotations (e.g., @Nullable String foo).
     */
    private boolean isFieldNullableInJava(Class<?> clazz, String propertyName) {
        if (clazz == null) {
            return false;
        }

        // Support Java Records
        if (clazz.isRecord()) {
            for (var component : clazz.getRecordComponents()) {
                if (component.getName().equals(propertyName)) {
                    return hasNullableAnnotation(component.getAnnotations()) ||
                           hasNullableAnnotation(component.getAnnotatedType().getAnnotations());
                }
            }
        }

        // Walk class hierarchy for standard POJOs
        Class<?> current = clazz;
        while (current != null && current != Object.class) {
            try {
                final var field = current.getDeclaredField(propertyName);
                return hasNullableAnnotation(field.getAnnotations()) ||
                       hasNullableAnnotation(field.getAnnotatedType().getAnnotations());
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        return false;
    }

    private boolean hasNullableAnnotation(Annotation[] annotations) {
        for (var annotation : annotations) {
            if (annotation.annotationType().getSimpleName().equals("Nullable")) {
                return true;
            }
        }
        return false;
    }

    private boolean isSchemaNullable(Schema<?> propSchema, Map<String, Schema> allSchemas) {
        if (Boolean.TRUE.equals(propSchema.getNullable())) {
            return true;
        }
        if (propSchema.getTypes() != null && propSchema.getTypes().contains("null")) {
            return true;
        }
        if (propSchema.get$ref() != null) {
            final var target = allSchemas.get(extractSchemaName(propSchema.get$ref()));
            if (target != null) {
                return Boolean.TRUE.equals(target.getNullable()) ||
                       target.getTypes() != null && target.getTypes().contains("null");
            }
        }
        return false;
    }

    private String extractSchemaName(String ref) {
        return ref.startsWith(COMPONENT_REF_PREFIX) ? ref.substring(COMPONENT_REF_PREFIX.length()) : ref;
    }
}
