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

import java.util.List;

import de.learnlib.benchmarking.util.filter.RequestLogger;
import de.learnlib.benchmarking.util.filter.TransactionFilter;
import de.learnlib.setting.LearnLibProperty;
import de.learnlib.setting.LearnLibSettings;
import io.avaje.inject.BeanScope;
import io.avaje.jex.Jex;
import io.avaje.jex.Routing;
import io.avaje.jex.staticcontent.StaticContent;
import io.swagger.v3.oas.annotations.ExternalDocumentation;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.tags.Tag;

@OpenAPIDefinition(info = @Info(title = "LearnLib Benchmarking",
                                description = "A microservice for benchmarking active automata learning algorithms.",
                                license = @License(name = "Apache 2.0", identifier = "Apache-2.0"),
                                version = "${project.version}"),
                   tags = {@Tag(name = "misc",
                                description = "Miscellaneous endpoints for listing experiments, accessing statistics, etc."),
                           @Tag(name = "learner", description = "Endpoints for benchmarking learner implementations."),
                           @Tag(name = "tester", description = "Endpoints for benchmarking tester implementations."),
                           @Tag(name = "hypothesis",
                                description = "Endpoints for accessing and checking hypotheses of experiments.")},
                   externalDocs = @ExternalDocumentation(description = "View Third-Party Dependencies & Licenses",
                                                         url = "/licenses"))
public final class Main {

    private static final int DEFAULT_PORT = 8080;
    private static final int PORT =
            LearnLibSettings.getInstance().getInt(LearnLibProperty.BENCHMARKING_PORT, DEFAULT_PORT);

    private Main() {
        // prevent instantiation
    }

    static void main() {
        final Jex jex = buildJex();
        jex.port(PORT).start();
    }

    public static Jex buildJex() {
        final StaticContent swaggerResources = StaticContent.ofClassPath("/swagger/")
                                                            .route("/")
                                                            .directoryIndex("index.html")
                                                            .resourceLoader(Main.class)
                                                            .build();
        final StaticContent openAPIResource = StaticContent.ofClassPath("/meta/openapi.json")
                                                           .route("/openapi.json")
                                                           .resourceLoader(Main.class)
                                                           .build();
        final StaticContent licensesResource = StaticContent.ofClassPath("/licenses/")
                                                            .route("/licenses")
                                                            .directoryIndex("index.html")
                                                            .resourceLoader(Main.class)
                                                            .build();

        final List<Routing.HttpService> services;
        try (BeanScope beanScope = BeanScope.builder().build()) {
            services = beanScope.list(Routing.HttpService.class);
        }

        return Jex.create()
                  .plugin(swaggerResources)
                  .plugin(openAPIResource)
                  .plugin(licensesResource)
                  .routing(services)
                  .config(cfg -> cfg.maxRequestSize(-1))
                  .filter(new TransactionFilter())
                  .filter(new RequestLogger());
    }
}
