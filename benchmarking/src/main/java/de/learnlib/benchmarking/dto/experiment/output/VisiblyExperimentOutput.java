package de.learnlib.benchmarking.dto.experiment.output;

import java.util.Collection;

import io.avaje.jsonb.Json;
import net.automatalib.serialization.json.model.input.VPAInputs;

@Json
public record VisiblyExperimentOutput(long id, VPAInputs alphabet) implements ExperimentOutput {

    @Override
    public Collection<String> symbols() {
        return alphabet.toAlphabet();
    }
}
