package de.learnlib.benchmarking;

import java.util.List;

import de.learnlib.benchmarking.util.filter.RequestLogger;
import de.learnlib.benchmarking.util.filter.TransactionFilter;
import io.avaje.inject.BeanScope;
import io.avaje.jex.Jex;
import io.avaje.jex.Routing;
import io.avaje.jex.staticcontent.StaticContent;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.tags.Tag;

@OpenAPIDefinition(info = @Info(title = "LearnLib Benchmarking",
                                description = "A microservice for benchmarking active automata learning algorithms."),
                   tags = {@Tag(name = "misc",
                                description = "Miscellaneous endpoints for listing experiments, accessing statistics, etc."),
                           @Tag(name = "learner", description = "Endpoints for benchmarking your learner."),
                           @Tag(name = "tester", description = "Endpoints for benchmarking your tester."),
                           @Tag(name = "hypothesis",
                                description = "Endpoints for accessing and checking hypotheses of experiments.")})
public class Main {

    public static void main(String[] args) {
        final var jex = buildJex();
        jex.start();
    }

    public static Jex buildJex() {
        final var swaggerResources = StaticContent.ofClassPath("/swagger/")
                                                  .route("/")
                                                  .directoryIndex("index.html")
                                                  .resourceLoader(Main.class)
                                                  .build();
        final var openAPIResource = StaticContent.ofClassPath("/meta/openapi.json")
                                                 .route("/openapi.json")
                                                 .resourceLoader(Main.class)
                                                 .build();

        final List<Routing.HttpService> services;
        try (BeanScope beanScope = BeanScope.builder().build()) {
            services = beanScope.list(Routing.HttpService.class);
        }

        return Jex.create()
                  .plugin(swaggerResources)
                  .plugin(openAPIResource)
                  .routing(services)
                  .config(cfg -> cfg.maxRequestSize(-1))
                  .filter(new TransactionFilter())
                  .filter(new RequestLogger());
    }
}
