/* Copyright (C) 2013-2026 TU Dortmund University
 * This file is part of LearnLib <https://learnlib.de>.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package de.learnlib.benchmarking.util;

import de.learnlib.benchmarking.exception.ExperimentNotFoundException;
import de.learnlib.benchmarking.exception.ExperimentNotYetFinishedException;
import de.learnlib.benchmarking.exception.KindOrTypeMismatchException;
import de.learnlib.benchmarking.exception.ModelNotLoadableException;
import de.learnlib.benchmarking.exception.NoResumableLearnerException;
import de.learnlib.factory.UnsupportedCombinationException;
import io.avaje.http.api.Controller;
import io.avaje.http.api.ExceptionHandler;
import io.avaje.http.api.MediaType;
import io.avaje.http.api.Produces;
import jakarta.inject.Singleton;

/**
 * Transform exceptions into HTTP responses.
 */
@Controller
@Singleton
public class ExceptionMapper {

    @ExceptionHandler
    @Produces(value = MediaType.TEXT_PLAIN, statusCode = ExperimentNotFoundException.STATUS)
    public String exceptionCtx(ExperimentNotFoundException ex) {
        return ex.getMessage();
    }

    @ExceptionHandler
    @Produces(value = MediaType.TEXT_PLAIN, statusCode = ExperimentNotYetFinishedException.STATUS)
    public String exceptionCtx(ExperimentNotYetFinishedException ex) {
        return ex.getMessage();
    }
    @ExceptionHandler
    @Produces(value = MediaType.TEXT_PLAIN, statusCode = KindOrTypeMismatchException.STATUS)
    public String exceptionCtx(KindOrTypeMismatchException ex) {
        return ex.getMessage();
    }


    @ExceptionHandler
    @Produces(value = MediaType.TEXT_PLAIN, statusCode = ModelNotLoadableException.STATUS)
    public String exceptionCtx(ModelNotLoadableException ex) {
        return ex.getMessage();
    }

    @ExceptionHandler
    @Produces(value = MediaType.TEXT_PLAIN, statusCode = NoResumableLearnerException.STATUS)
    public String exceptionCtx(NoResumableLearnerException ex) {
        return ex.getMessage();
    }

    @ExceptionHandler
    @Produces(value = MediaType.TEXT_PLAIN, statusCode = KindOrTypeMismatchException.STATUS)
    public String exceptionCtx(UnsupportedCombinationException ex) {
        return ex.getMessage();
    }
}
