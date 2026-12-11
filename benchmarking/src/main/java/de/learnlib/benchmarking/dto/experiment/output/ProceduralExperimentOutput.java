package de.learnlib.benchmarking.dto.experiment.output;

import java.util.Collection;

import io.avaje.jsonb.Json;
import net.automatalib.serialization.json.model.input.ProceduralInputs;

@Json
public record ProceduralExperimentOutput(long id, ProceduralInputs alphabet) implements ExperimentOutput {

    @Override
    public Collection<String> symbols() {
        return alphabet.toAlphabet();
    }
}
