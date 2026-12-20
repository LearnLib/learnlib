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
package de.learnlib.factory.adapter;

import java.util.Collection;

import de.learnlib.factory.option.EQOParams;
import de.learnlib.factory.option.EQOracle;
import de.learnlib.oracle.EquivalenceOracle;
import net.automatalib.serialization.InputModelSerializer;

/**
 * A utility interface to give various equivalence oracle creation methods a material type.
 *
 * @param <M>
 *         model type
 * @param <I>
 *         input symbol type
 * @param <D>
 *         output domain type
 * @param <OR>
 *         membership oracle type
 */
@FunctionalInterface
public interface EQOConstructor<M, I, D, OR> {

    EquivalenceOracle<M, I, D> constructEquivalenceOracle(Collection<EQOracle> oracles,
                                                          EQOParams eqoParams,
                                                          OR oracle,
                                                          InputModelSerializer<I, M> serializer);
}
