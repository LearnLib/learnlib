package de.learnlib.benchmarking.entity;

import java.time.ZonedDateTime;

import de.learnlib.factory.option.Type;
import jakarta.persistence.Entity;
import jakarta.persistence.Lob;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DBLearnerExperiment extends DBExperiment {

    public DBLearnerExperiment(Type type,
                               String model,
                               ZonedDateTime timestamp,
                               String alphabetAsJson,
                               String eqoConfigAsJson) {
        super(type, model, timestamp, alphabetAsJson, new DBStatistics());
        this.eqoConfigAsJson = eqoConfigAsJson;
    }

    @Lob
    private String eqoConfigAsJson;

    @Override
    public Kind getKind() {
        return Kind.LEARNER;
    }
}
