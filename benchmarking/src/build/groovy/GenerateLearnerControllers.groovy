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
import org.apache.maven.project.MavenProject

MavenProject getProject() { binding.variables['project'] as MavenProject }

def specs = [
        [suffix: 'DFA', path: '/learner/dfa', mqout: 'List<Boolean>', ceout: 'AcceptorCounterexampleOutput', spec: 'DFASpecification', expout: 'RegularExperimentOutput', imports: ['java.util.List', 'de.learnlib.benchmarking.dto.counterexample.AcceptorCounterexampleOutput', 'net.automatalib.serialization.json.model.DFASpecification', 'de.learnlib.benchmarking.dto.experiment.output.RegularExperimentOutput']],
        [suffix: 'NFA', path: '/learner/nfa', mqout: 'List<Boolean>', ceout: 'AcceptorCounterexampleOutput', spec: 'NFASpecification', expout: 'RegularExperimentOutput', imports: ['java.util.List', 'de.learnlib.benchmarking.dto.counterexample.AcceptorCounterexampleOutput', 'net.automatalib.serialization.json.model.NFASpecification', 'de.learnlib.benchmarking.dto.experiment.output.RegularExperimentOutput']],
        [suffix: 'Mealy', path: '/learner/mealy', mqout: 'List<List<String>>', ceout: 'TransducerCounterexampleOutput', spec: 'MealySpecification', expout: 'RegularExperimentOutput', imports: ['java.util.List', 'de.learnlib.benchmarking.dto.counterexample.TransducerCounterexampleOutput', 'net.automatalib.serialization.json.model.MealySpecification', 'de.learnlib.benchmarking.dto.experiment.output.RegularExperimentOutput']],
        [suffix: 'SBA', path: '/learner/sba', mqout: 'List<Boolean>', ceout: 'AcceptorCounterexampleOutput', spec: 'SBASpecification', expout: 'ProceduralExperimentOutput', imports: ['java.util.List', 'de.learnlib.benchmarking.dto.counterexample.AcceptorCounterexampleOutput', 'net.automatalib.serialization.json.model.SBASpecification', 'de.learnlib.benchmarking.dto.experiment.output.ProceduralExperimentOutput']],
        [suffix: 'SPA', path: '/learner/spa', mqout: 'List<Boolean>', ceout: 'AcceptorCounterexampleOutput', spec: 'SPASpecification', expout: 'ProceduralExperimentOutput', imports: ['java.util.List', 'de.learnlib.benchmarking.dto.counterexample.AcceptorCounterexampleOutput', 'net.automatalib.serialization.json.model.SPASpecification', 'de.learnlib.benchmarking.dto.experiment.output.ProceduralExperimentOutput']],
        [suffix: 'SPMM', path: '/learner/spmm', mqout: 'List<List<String>>', ceout: 'TransducerCounterexampleOutput', spec: 'SPMMSpecification', expout: 'ProceduralExperimentOutput', imports: ['java.util.List', 'de.learnlib.benchmarking.dto.counterexample.TransducerCounterexampleOutput', 'net.automatalib.serialization.json.model.SPMMSpecification', 'de.learnlib.benchmarking.dto.experiment.output.ProceduralExperimentOutput']],
        [suffix: 'VPA', path: '/learner/vpa', mqout: 'List<Boolean>', ceout: 'AcceptorCounterexampleOutput', spec: 'OneSEVPASpecification', expout: 'VisiblyExperimentOutput', imports: ['java.util.List', 'de.learnlib.benchmarking.dto.counterexample.AcceptorCounterexampleOutput', 'net.automatalib.serialization.json.model.OneSEVPASpecification', 'de.learnlib.benchmarking.dto.experiment.output.VisiblyExperimentOutput']],
]

def baseFile = new File(project.build.sourceDirectory as String, '/de/learnlib/benchmarking/api/LearnerEndpoint.java')
def outDir = new File(project.build.directory as String, 'generated-sources/controllers/de/learnlib/benchmarking/api/')
outDir.mkdirs()

def baseCode = baseFile.getText('UTF-8')

specs.each { spec ->
    def generated = baseCode
            .replace('public interface LearnerEndpoint<MQOUT, CEOUT, SPEC, EXPOUT extends ExperimentOutput>',
                    """${spec.imports.collect { "import ${it};" }.join('\n')}
                       @io.avaje.http.api.Path("${spec.path}")
                       public interface LearnerEndpoint${spec.suffix} extends LearnerEndpoint<MQOUT, CEOUT, SPEC, EXPOUT>""")
            .replace('MQOUT', "${spec.mqout}")
            .replace('CEOUT', "${spec.ceout}")
            .replace('SPEC', "${spec.spec}")
            .replace('EXPOUT', "${spec.expout}")
            .replace('//<TAG>', "@io.swagger.v3.oas.annotations.tags.Tag(name = \"learner:${spec.suffix}\")")

    new File(outDir, "LearnerEndpoint${spec.suffix}.java").setText(generated, 'UTF-8')
}
