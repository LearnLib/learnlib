package de.learnlib.benchmarking.api;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutionException;

import de.learnlib.benchmarking.dto.experiment.input.TesterExperimentInput;
import de.learnlib.benchmarking.dto.experiment.output.ExperimentOutput;
import io.avaje.http.api.Post;
import io.swagger.v3.oas.annotations.tags.Tag;
import net.automatalib.exception.FormatException;
import org.checkerframework.checker.nullness.qual.Nullable;

public interface TesterEndpoint<CEOUT, EXPOUT extends ExperimentOutput> {

    //<TAG>
    @Post("experiment")
    EXPOUT createExperiment(TesterExperimentInput data) throws IOException, FormatException;

    /**
     * Checks whether the provided test queries expose a counterexample between the current hypothesis and the SUL of
     * the given experiment. In case a counterexample is found, this call blocks until the subsequent hypothesis
     * refinement has finished. This means that after this call returns, a fresh hypothesis can be directly obtained.
     * Only test queries up until a counterexample has been found will be counted towards the experiment statistics.
     *
     * @param id
     *         the experiment id
     * @param testQueries
     *         the queries to check
     *
     * @return the test query (including the SUL's response) if a counterexample has been found, {@code null} otherwise
     */
    //<TAG>
    @Post("/counterexample/{id}")
    @Nullable
    CEOUT checkForCounterexamples(long id, List<List<String>> testQueries)
            throws ExecutionException, InterruptedException, IOException;

}
