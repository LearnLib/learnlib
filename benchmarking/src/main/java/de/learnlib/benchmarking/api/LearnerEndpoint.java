package de.learnlib.benchmarking.api;

import java.io.IOException;
import java.util.List;

import de.learnlib.benchmarking.dto.experiment.input.LearnerExperimentInput;
import de.learnlib.benchmarking.dto.experiment.output.ExperimentOutput;
import io.avaje.http.api.Post;
import io.avaje.http.api.Produces;
import net.automatalib.exception.FormatException;
import org.checkerframework.checker.nullness.qual.Nullable;

public interface LearnerEndpoint<MQOUT, CEOUT, SPEC, EXPOUT extends ExperimentOutput> {

    //<TAG>
    @Post("experiment")
    EXPOUT createExperiment(LearnerExperimentInput data) throws IOException, FormatException;

    /**
     * Submit queries to be answered by the respective system under learning.
     *
     * @param id
     *         the experiment id
     * @param queries
     *         the list of queries to answer
     *
     * @return the (ordered) list of responses to the queries
     */
    //<TAG>
    @Post("/queries/{id}")
    @Produces(statusCode = 200)
    MQOUT answerQueries(long id, List<List<String>> queries);

    /**
     * Submit a (tentative) hypothesis model to let the experiment runner search for counterexamples. This call blocks
     * until the equivalence oracle specified by your experiment configurations has reached a conclusion.
     *
     * @param id
     *         the experiment id
     * @param hypothesis
     *         the hypothesis (encoded in the .dot format)
     *
     * @return a counterexample to the provided hypothesis or {@code null} if no such counterexample can be found
     */
    //<TAG>
    @Post("/counterexample/{id}")
    @Produces(statusCode = 200)
    @Nullable CEOUT findCounterExample(long id, SPEC hypothesis);
}
