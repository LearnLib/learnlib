package de.learnlib.benchmarking.dto.experiment.output;

import java.util.Collection;
import java.util.Collections;

import io.avaje.jsonb.Json;
import net.automatalib.serialization.json.model.input.RegularInputs;

@Json
public record RegularExperimentOutput(long id, RegularInputs alphabet) implements ExperimentOutput {

    @Override
    public Collection<String> symbols() {
        return Collections.unmodifiableList(alphabet.symbols());
    }
}
