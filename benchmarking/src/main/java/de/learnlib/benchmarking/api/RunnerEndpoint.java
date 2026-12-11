package de.learnlib.benchmarking.api;

import java.io.IOException;

import de.learnlib.benchmarking.dto.experiment.input.RunnerExperimentInput;
import io.avaje.http.api.Path;
import io.avaje.http.api.Post;
import io.swagger.v3.oas.annotations.tags.Tag;
import net.automatalib.exception.FormatException;

/**
 * The endpoint for all experiment related requests.
 */
@Path("run")
public interface RunnerEndpoint {

    @Post
    @Tag(name = "misc")
    long createExperiment(RunnerExperimentInput data) throws IOException, FormatException;
}
