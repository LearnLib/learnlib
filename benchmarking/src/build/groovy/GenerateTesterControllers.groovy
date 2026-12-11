import org.apache.maven.project.MavenProject

MavenProject getProject() { binding.variables['project'] as MavenProject }

def specs = [
        [suffix: 'DFA', path: '/tester/dfa', ceout: 'AcceptorResponseDTO', expout: 'RegularExperimentOutput', imports: ['de.learnlib.benchmarking.dto.AcceptorResponseDTO','de.learnlib.benchmarking.dto.experiment.output.RegularExperimentOutput']],
        [suffix: 'Mealy', path: '/tester/mealy', ceout: 'TransducerResponseDTO', expout: 'RegularExperimentOutput', imports: ['de.learnlib.benchmarking.dto.TransducerResponseDTO', 'de.learnlib.benchmarking.dto.experiment.output.RegularExperimentOutput']],
]

def baseFile = new File(project.build.sourceDirectory as String, '/de/learnlib/benchmarking/api/TesterEndpoint.java')
def outDir = new File(project.build.directory as String, 'generated-sources/controllers/de/learnlib/benchmarking/api/')
outDir.mkdirs()

def baseCode = baseFile.getText('UTF-8')

specs.each { spec ->
    def generated = baseCode
            .replace('public interface TesterEndpoint<CEOUT, EXPOUT extends ExperimentOutput>',
                    """${spec.imports.collect { "import ${it};" }.join('\n')}
                       @io.avaje.http.api.Path("${spec.path}")
                       public interface TesterEndpoint${spec.suffix} extends TesterEndpoint<CEOUT, EXPOUT>""")
            .replace('CEOUT', "${spec.ceout}")
            .replace('EXPOUT', "${spec.expout}")
            .replace('//<TAG>', "@io.swagger.v3.oas.annotations.tags.Tag(name = \"tester:${spec.suffix}\")")

    new File(outDir, "TesterEndpoint${spec.suffix}.java").setText(generated, 'UTF-8')
}
