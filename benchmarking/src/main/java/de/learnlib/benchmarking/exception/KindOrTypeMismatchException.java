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
package de.learnlib.benchmarking.exception;

public class KindOrTypeMismatchException extends RuntimeException {

    public static final int STATUS = 422; // Unprocessable Content
    public static final String CONDITION = "if the experiment has the wrong kind or type for this endpoint";
    public static final String MSG = "Experiment has the wrong kind or model type for this endpoint";

    public KindOrTypeMismatchException() {
        super(MSG);
    }
}
