package de.learnlib.benchmarking.api;

import java.io.IOException;

import io.avaje.http.api.Get;
import io.avaje.http.api.OpenAPIResponse;
import io.avaje.http.api.Post;
import io.avaje.http.api.Produces;
import io.swagger.v3.oas.annotations.tags.Tag;
import net.automatalib.exception.FormatException;

public interface HypothesisEndpoint<HYP> {

    /**
     * Returns the current hypothesis of the given experiment. For a tester-based experiment, this returns the current
     * hypothesis of the learner. For a runner-based experiment, this returns the final hypothesis of the whole
     * experiment. Any other experiment type returns an error.
     *
     * @param id
     *         the experiment id
     *
     * @return the current hypothesis
     */
    //<TAG>
    @Get("{id}")
    @OpenAPIResponse(responseCode = 400, description = "if the experiment has no hypothesis model")
    @OpenAPIResponse(responseCode = 409,
                     description = "if the hypothesis is not yet available (e.g., if the runner hasn't finished yet)")
    HYP getHypothesis(long id) throws IOException;

    /**
     * Returns whether the given hypothesis is equivalent to the model of the specified experiment.
     *
     * @param id
     *         the experiment id
     * @param hypothesis
     *         the hypothesis to check
     *
     * @return {@code true} if the given hypothesis is equivalent to the model of the specified experiment,
     * {@code false} otherwise
     *
     * @throws IOException
     *         if reading the model fails
     * @throws FormatException
     *         if reading the model fails
     */
    //<TAG>
    @Post("{id}")
    @Produces(statusCode = 200)
    boolean testEquivalence(long id, HYP hypothesis) throws IOException, FormatException;

}
