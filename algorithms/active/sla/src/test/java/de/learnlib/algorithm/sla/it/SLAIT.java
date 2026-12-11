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
package de.learnlib.algorithm.sla.it;

import de.learnlib.algorithm.sla.SLALearner;
import de.learnlib.oracle.MembershipOracle.MealyMembershipOracle;
import de.learnlib.testsupport.it.AbstractMealyLearnerIT;
import de.learnlib.testsupport.it.variant.LearnerVariantList;
import net.automatalib.alphabet.Alphabet;

public class SLAIT extends AbstractMealyLearnerIT {

    @Override
    protected <I, O> void addLearnerVariants(Alphabet<I> alphabet,
                                             int targetSize,
                                             MealyMembershipOracle<I, O> mqOracle,
                                             LearnerVariantList.MealyLearnerVariantList<I, O> variants) {
        final int maxRounds = targetSize*alphabet.size();
        variants.addLearnerVariant("sla", new SLALearner<>(alphabet, mqOracle), maxRounds);
    }

    @Override
    protected boolean requiresQueriesDuringHypothesisTraversal() {
        return true;
    }
}
