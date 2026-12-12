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

import de.learnlib.benchmarking.dto.EQOConfig;
import io.avaje.inject.Bean;
import io.avaje.inject.Factory;
import io.avaje.jsonb.JsonType;
import io.avaje.jsonb.Jsonb;
import jakarta.inject.Singleton;
import net.automatalib.serialization.json.model.DFASpecification;
import net.automatalib.serialization.json.model.MealySpecification;
import net.automatalib.serialization.json.model.NFASpecification;
import net.automatalib.serialization.json.model.OneSEVPASpecification;
import net.automatalib.serialization.json.model.SBASpecification;
import net.automatalib.serialization.json.model.SPASpecification;
import net.automatalib.serialization.json.model.SPMMSpecification;
import net.automatalib.serialization.json.model.input.ProceduralInputs;
import net.automatalib.serialization.json.model.input.RegularInputs;
import net.automatalib.serialization.json.model.input.VPAInputs;

@Factory
public class JsonFactory {

    private static final Jsonb JSONB = Jsonb.builder().build();

    @Bean
    @Singleton
    public JsonType<EQOConfig> eqoParamsParser() {
        return JSONB.type(EQOConfig.class);
    }

    @Bean
    @Singleton
    public JsonType<RegularInputs> regularInputParser() {
        return JSONB.type(RegularInputs.class);
    }

    @Bean
    @Singleton
    public JsonType<ProceduralInputs> proceduralInputParser() {
        return JSONB.type(ProceduralInputs.class);
    }

    @Bean
    @Singleton
    public JsonType<VPAInputs> vpaInputParser() {
        return JSONB.type(VPAInputs.class);
    }

    @Bean
    @Singleton
    public JsonType<DFASpecification> dfaSpecParser() {
        return JSONB.type(DFASpecification.class);
    }

    @Bean
    @Singleton
    public JsonType<NFASpecification> nfaSpecParser() {
        return JSONB.type(NFASpecification.class);
    }

    @Bean
    @Singleton
    public JsonType<MealySpecification> mealySpecParser() {
        return JSONB.type(MealySpecification.class);
    }

    @Bean
    @Singleton
    public JsonType<SPASpecification> spaSpecParser() {
        return JSONB.type(SPASpecification.class);
    }

    @Bean
    @Singleton
    public JsonType<SBASpecification> sbaSpecParser() {
        return JSONB.type(SBASpecification.class);
    }

    @Bean
    @Singleton
    public JsonType<SPMMSpecification> spmmSpecParser() {
        return JSONB.type(SPMMSpecification.class);
    }

    @Bean
    @Singleton
    public JsonType<OneSEVPASpecification> vpaSpecParser() {
        return JSONB.type(OneSEVPASpecification.class);
    }
}
