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
        [suffix: 'DFA', path: '/hypothesis/dfa', hyp: 'DFASpecification', imports: ['net.automatalib.serialization.json.model.DFASpecification']],
        [suffix: 'NFA', path: '/hypothesis/nfa', hyp: 'NFASpecification', imports: ['net.automatalib.serialization.json.model.NFASpecification']],
        [suffix: 'Mealy', path: '/hypothesis/mealy', hyp: 'MealySpecification', imports: ['net.automatalib.serialization.json.model.MealySpecification']],
        [suffix: 'SBA', path: '/hypothesis/sba', hyp: 'SBASpecification', imports: ['net.automatalib.serialization.json.model.SBASpecification']],
        [suffix: 'SPA', path: '/hypothesis/spa', hyp: 'SPASpecification', imports: ['net.automatalib.serialization.json.model.SPASpecification']],
        [suffix: 'SPMM', path: '/hypothesis/spmm', hyp: 'SPMMSpecification', imports: ['net.automatalib.serialization.json.model.SPMMSpecification']],
        [suffix: 'VPA', path: '/hypothesis/vpa', hyp: 'OneSEVPASpecification', imports: ['net.automatalib.serialization.json.model.OneSEVPASpecification']],
]

def baseFile = new File(project.build.sourceDirectory as String, '/de/learnlib/benchmarking/api/HypothesisEndpoint.java')
def outDir = new File(project.build.directory as String, 'generated-sources/controllers/de/learnlib/benchmarking/api/')
outDir.mkdirs()

def baseCode = baseFile.getText('UTF-8')

specs.each { spec ->
    def generated = baseCode
            .replaceFirst('(?s)/\\*\\*.*?\\*/\\s*', '') // remove class-level JavaDoc
            .replace('public interface HypothesisEndpoint<HYP>',
                    """${spec.imports.collect { "import ${it};" }.join('\\n')}
                       @io.avaje.http.api.Path("${spec.path}")
                       public interface HypothesisEndpoint${spec.suffix} extends HypothesisEndpoint<HYP>""")
            .replace('HYP', "${spec.hyp}")
            .replace('//<TAG>', "@io.swagger.v3.oas.annotations.tags.Tag(name = \"hypothesis:${spec.suffix}\")")

    new File(outDir, "HypothesisEndpoint${spec.suffix}.java").setText(generated, 'UTF-8')
}
