package de.learnlib.benchmarking.entity;

import java.time.ZonedDateTime;

import de.learnlib.factory.option.Type;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Lob;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DBRunnerExperiment extends DBExperiment {

    @Enumerated(EnumType.STRING)
    @Setter
    private Status status;

    @Lob
    @Setter
    private String finalHypothesisAsJson;

    public DBRunnerExperiment(Type type, String model, ZonedDateTime timestamp, String alphabetAsJson, Status status) {
        super(type, model, timestamp, alphabetAsJson, new DBStatistics());
        this.status = status;
    }

    @Override
    public Kind getKind() {
        return Kind.RUNNER;
    }

    public enum Status {
        RUNNING,
        FINISHED
    }
}
