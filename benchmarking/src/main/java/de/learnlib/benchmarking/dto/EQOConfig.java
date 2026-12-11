package de.learnlib.benchmarking.dto;

import java.util.List;

import de.learnlib.factory.option.EQOParams;
import de.learnlib.factory.option.EQOracle;
import io.avaje.jsonb.Json;
import io.avaje.jsonb.Json.Import;

@Json
@Import({EQOracle.class, EQOParams.class})
public record EQOConfig(List<EQOracle> oracles, EQOParams params) {}
