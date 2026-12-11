import org.apache.maven.project.MavenProject

MavenProject getProject() { binding.variables['project'] as MavenProject }

def specs = [
        [suffix: 'DFA', path: '/hypothesis/dfa', hyp: 'net.automatalib.serialization.json.model.DFASpecification'],
        [suffix: 'NFA', path: '/hypothesis/nfa', hyp: 'net.automatalib.serialization.json.model.NFASpecification'],
        [suffix: 'Mealy', path: '/hypothesis/mealy', hyp: 'net.automatalib.serialization.json.model.MealySpecification'],
        [suffix: 'SBA', path: '/hypothesis/sba', hyp: 'net.automatalib.serialization.json.model.SBASpecification'],
        [suffix: 'SPA', path: '/hypothesis/spa', hyp: 'net.automatalib.serialization.json.model.SPASpecification'],
        [suffix: 'SPMM', path: '/hypothesis/spmm', hyp: 'net.automatalib.serialization.json.model.SPMMSpecification'],
        [suffix: 'VPA', path: '/hypothesis/vpa', hyp: 'net.automatalib.serialization.json.model.OneSEVPASpecification'],
]

def baseFile = new File(project.build.sourceDirectory as String, '/de/learnlib/benchmarking/api/HypothesisEndpoint.java')
def outDir = new File(project.build.directory as String, 'generated-sources/controllers/de/learnlib/benchmarking/api/')
outDir.mkdirs()

def baseCode = baseFile.getText('UTF-8')

specs.each { spec ->
    def generated = baseCode
            .replace('public interface HypothesisEndpoint<HYP>',
                    """@io.avaje.http.api.Path("${spec.path}")
                       public interface HypothesisEndpoint${spec.suffix} extends HypothesisEndpoint<HYP>""")
            .replace('HYP', "${spec.hyp}")
            .replace('//<TAG>', "@io.swagger.v3.oas.annotations.tags.Tag(name = \"hypothesis:${spec.suffix}\")")

    new File(outDir, "HypothesisEndpoint${spec.suffix}.java").setText(generated, 'UTF-8')
}
