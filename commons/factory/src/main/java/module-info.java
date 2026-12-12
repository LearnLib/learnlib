open module de.learnlib.common.factory {

    requires de.learnlib.algorithm.adt;
    requires de.learnlib.algorithm.dhc;
    requires de.learnlib.algorithm.kv;
    requires de.learnlib.algorithm.lambda;
    requires de.learnlib.algorithm.lsharp;
    requires de.learnlib.algorithm.lstar;
    requires de.learnlib.algorithm.nlstar;
    requires de.learnlib.algorithm.observationpack;
    requires de.learnlib.algorithm.observationpack.vpa;
    requires de.learnlib.algorithm.procedural;
    requires de.learnlib.algorithm.sparse;
    requires de.learnlib.algorithm.ttt;
    requires de.learnlib.algorithm.ttt.vpa;
    requires de.learnlib.api;
    requires de.learnlib.common.util;
    requires de.learnlib.oracle.equivalence;

    requires net.automatalib.api;
    requires net.automatalib.core;
    requires net.automatalib.serialization.aut;
    requires net.automatalib.serialization.ba;
    requires net.automatalib.serialization.dot;
    requires net.automatalib.serialization.json;
    requires net.automatalib.serialization.learnlibv2;
    requires net.automatalib.serialization.mata;
    requires net.automatalib.serialization.saf;
    requires net.automatalib.serialization.taf;
    requires net.automatalib.util;

    requires static info.picocli;
    requires static io.avaje.jsonb;
    requires static org.checkerframework.checker.qual;

    exports de.learnlib.factory;
    exports de.learnlib.factory.adapter;
    exports de.learnlib.factory.option;
}