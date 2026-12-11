import de.learnlib.benchmarking.BenchmarkingModule;
import de.jsonb.GeneratedJsonComponent;
import io.avaje.inject.spi.InjectExtension;
import io.avaje.jsonb.spi.JsonbExtension;

open module de.learnlib.benchmarking {

    requires java.compiler;

    requires de.learnlib.api;
    requires de.learnlib.common.util;
    requires de.learnlib.common.factory;
    requires de.learnlib.oracle.equivalence;

    requires net.automatalib.api;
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

    requires org.apache.fory.core;

    requires org.eclipse.persistence.jpa;
    requires org.eclipse.persistence.jpa.jpql;
    requires org.objectweb.asm;

    requires org.slf4j;

    requires static io.swagger.v3.oas.annotations;
    requires static lombok;
    requires static org.checkerframework.checker.qual;

    uses jakarta.persistence.spi.PersistenceProvider;

    provides InjectExtension with BenchmarkingModule;
    provides JsonbExtension with GeneratedJsonComponent;
}
