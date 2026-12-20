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

import de.jsonb.GeneratedJsonComponent;
import de.learnlib.benchmarking.BenchmarkingModule;
import io.avaje.inject.spi.InjectExtension;
import io.avaje.jsonb.spi.JsonbExtension;

/**
 * A module for building a (docker-based) microservice for benchmarking active learning algorithms.
 * <p>
 * <b>Note:</b> This artifact is not intended as a library and therefore not deployed to Maven Central but instead
 * provided as a direct download (e.g., from GitHub packages).
 */
// needs to be open for jex to find our resources
open module de.learnlib.benchmarking {

    requires java.compiler;

    requires de.learnlib.api;
    requires de.learnlib.common.util;
    requires de.learnlib.common.factory;
    requires de.learnlib.oracle.equivalence;
    requires de.learnlib.setting;

    requires net.automatalib.api;
    requires net.automatalib.common.util;
    requires net.automatalib.core;
    requires net.automatalib.serialization.dot;
    requires net.automatalib.serialization.json;
    requires net.automatalib.util;

    requires io.avaje.http.api;
    requires io.avaje.inject;
    requires io.avaje.inject.aop;
    requires io.avaje.jex;
    requires io.avaje.jex.staticcontent;
    requires io.avaje.jsonb;
    requires io.avaje.jsonb.plugin;

    requires jakarta.inject;
    requires jakarta.persistence;
    requires org.eclipse.persistence.core;
    // if omitted, EclipseLink won't find its services
    requires org.objectweb.asm;

    requires org.apache.fory.core;

    requires org.slf4j;

    requires static io.swagger.v3.oas.annotations;
    requires static lombok;
    requires static org.checkerframework.checker.qual;
    requires static org.jspecify;

    uses jakarta.persistence.spi.PersistenceProvider;

    provides InjectExtension with BenchmarkingModule;
    provides JsonbExtension with GeneratedJsonComponent;
}
