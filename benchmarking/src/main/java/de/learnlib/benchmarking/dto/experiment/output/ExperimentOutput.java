package de.learnlib.benchmarking.dto.experiment.output;

import java.util.Collection;

public interface ExperimentOutput {

    long id();

    Collection<String> symbols();
}
