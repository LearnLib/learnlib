package de.learnlib.cli.factory;

import de.learnlib.cli.option.Options;
import de.learnlib.cli.util.AdaptiveRunner;
import de.learnlib.cli.util.PresetRunner;
import de.learnlib.cli.util.Runner;
import de.learnlib.factory.EQOFactory;
import de.learnlib.factory.LearnerFactory;
import de.learnlib.factory.SerializerFactory;
import de.learnlib.factory.option.Learner;
import de.learnlib.factory.option.Type;

public class RunnerFactory {

    public static Runner getRunner(Type type, Options options) {

        return switch (type) {
            case DFA -> new PresetRunner<>(AlphabetFactory::getRegularAlphabet,
                                           MQOFactory::getAcceptorOracle,
                                           LearnerFactory::getDFALearner,
                                           EQOFactory::getRegularAcceptorOracles,
                                           SerializerFactory::getDFASerializer);
            case MEALY -> {
                if (options.learner == Learner.ADT || options.learner == Learner.L_SHARP) {
                    yield new AdaptiveRunner<>(AlphabetFactory::getRegularAlphabet,
                                               MQOFactory::getAdaptiveOracle,
                                               LearnerFactory::getAdaptiveLearner,
                                               EQOFactory::getAdaptiveOracles,
                                               SerializerFactory::getMealySerializer);
                } else {
                    yield new PresetRunner<>(AlphabetFactory::getRegularAlphabet,
                                             MQOFactory::getTransducerOracle,
                                             LearnerFactory::getMealyLearner,
                                             EQOFactory::getRegularOutputOracles,
                                             SerializerFactory::getMealySerializer);
                }
            }
            case NFA -> new PresetRunner<>(AlphabetFactory::getRegularAlphabet,
                                           MQOFactory::getAcceptorOracle,
                                           LearnerFactory::getNFALearner,
                                           EQOFactory::getNFAOracles,
                                           SerializerFactory::getNFASerializer);
            case SBA -> new PresetRunner<>(AlphabetFactory::getProceduralAlphabet,
                                           MQOFactory::getAcceptorOracle,
                                           LearnerFactory::getSBALearner,
                                           EQOFactory::getSBAOracles,
                                           SerializerFactory::getSBASerializer);
            case SPA -> new PresetRunner<>(AlphabetFactory::getProceduralAlphabet,
                                           MQOFactory::getAcceptorOracle,
                                           LearnerFactory::getSPALearner,
                                           EQOFactory::getSPAOracles,
                                           SerializerFactory::getSPASerializer);
            case SPMM -> new PresetRunner<>(AlphabetFactory::getProceduralAlphabet,
                                            MQOFactory::getTransducerOracle,
                                            LearnerFactory::getSPMMLearner,
                                            EQOFactory::getSPMMOracles,
                                            SerializerFactory::getSPMMSerializer);
            case VPA -> new PresetRunner<>(AlphabetFactory::getVPAlphabet,
                                           MQOFactory::getAcceptorOracle,
                                           LearnerFactory::getVPALearner,
                                           EQOFactory::getVPAOracles,
                                           SerializerFactory::getVPASerializer);
        };
    }

}
