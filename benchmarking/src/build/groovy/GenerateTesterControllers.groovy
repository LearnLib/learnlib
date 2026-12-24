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
        [suffix: 'DFA', path: '/tester/dfa', ceout: 'AcceptorCounterexampleOutput', expout: 'RegularExperimentOutput', imports: ['de.learnlib.benchmarking.dto.counterexample.AcceptorCounterexampleOutput','de.learnlib.benchmarking.dto.experiment.output.RegularExperimentOutput']],
        [suffix: 'Mealy', path: '/tester/mealy', ceout: 'TransducerCounterexampleOutput', expout: 'RegularExperimentOutput', imports: ['de.learnlib.benchmarking.dto.counterexample.TransducerCounterexampleOutput', 'de.learnlib.benchmarking.dto.experiment.output.RegularExperimentOutput']],
        [suffix: 'VPA', path: '/tester/vpa', ceout: 'AcceptorCounterexampleOutput', expout: 'VisiblyExperimentOutput', imports: ['de.learnlib.benchmarking.dto.counterexample.AcceptorCounterexampleOutput', 'de.learnlib.benchmarking.dto.experiment.output.VisiblyExperimentOutput']],
]

def baseFile = new File(project.build.sourceDirectory as String, '/de/learnlib/benchmarking/api/TesterEndpoint.java')
def outDir = new File(project.build.directory as String, 'generated-sources/controllers/de/learnlib/benchmarking/api/')
outDir.mkdirs()

def baseCode = baseFile.getText('UTF-8')

specs.each { spec ->
    def generated = baseCode
            .replaceFirst('(?s)/\\*\\*.*?\\*/\\s*', '') // remove class-level JavaDoc
            .replace('public interface TesterEndpoint<CEOUT, EXPOUT extends ExperimentOutput>',
                    """${spec.imports.collect { "import ${it};" }.join('\n')}
                       @io.avaje.http.api.Path("${spec.path}")
                       public interface TesterEndpoint${spec.suffix} extends TesterEndpoint<CEOUT, EXPOUT>""")
            .replace('CEOUT', "${spec.ceout}")
            .replace('EXPOUT', "${spec.expout}")
            .replace('//<TAG>', "@io.swagger.v3.oas.annotations.tags.Tag(name = \"tester:${spec.suffix}\")")

    new File(outDir, "TesterEndpoint${spec.suffix}.java").setText(generated, 'UTF-8')
}
