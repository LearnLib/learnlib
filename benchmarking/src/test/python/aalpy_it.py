import os
import sys


# Add the OpenAPI-generated Python client to the module path
sys.path.insert(0, os.path.abspath(sys.argv[1]))

import httpx2
from learn_lib_benchmarking_client.api.learner_mealy import post_learner_mealy_counterexample_id, \
    post_learner_mealy_queries_id, post_learner_mealy_experiment
from learn_lib_benchmarking_client.models import LearnerExperimentInput, Format, EQOConfig, EQOracle, EQOParams, \
    RandomWpMethod, RegularExperimentOutput, MealySpecification, RegularInputs, MealyStructure, InputOutputTransition

from learn_lib_benchmarking_client import Client

from aalpy.base import Oracle, SUL, Automaton
from aalpy.base.Automaton import InputType
from aalpy.learning_algs import run_KV
from aalpy.utils import save_automaton_to_file


class EndpointSUL(SUL):
    def __init__(self, _client: Client, _experiment: RegularExperimentOutput):
        super().__init__()
        self.client = _client
        self.experiment_id = _experiment.id

    def pre(self):
        raise NotImplementedError

    def post(self):
        raise NotImplementedError

    def step(self, letter):
        raise NotImplementedError

    def query(self, word):
        payload = [[str(sym) for sym in word]]
        response = post_learner_mealy_queries_id.sync(id=self.experiment_id, client=self.client, body=payload)
        assert len(response) == 1
        return response[0]


class EndpointEQO(Oracle):
    def __init__(self, _client: Client, _experiment: RegularExperimentOutput):
        super().__init__(_experiment.alphabet.symbols, None)
        self._client = _client
        self.experiment_id = _experiment.id

    def find_cex(self, hypothesis: Automaton) -> tuple[InputType, ...] | None:
        inputs = hypothesis.get_input_alphabet()
        spec = MealySpecification(
            inputs=RegularInputs(symbols=inputs),
            structure=self.hyp_to_struc(hypothesis))
        resp = post_learner_mealy_counterexample_id.sync(id=self.experiment_id, client=self._client, body=spec)
        if resp is None:
            return None
        else:
            return resp.input_

    def hyp_to_struc(self, hypothesis: Automaton) -> MealyStructure:
        init: str = None
        transitions = list()
        setup = hypothesis.to_state_setup()

        for state_id, trans in setup.items():
            if init is None:
                init = state_id
            for _input, (output, target_state_id) in trans.items():
                transitions.append(InputOutputTransition(src=state_id, in_=_input, out=output, tgt=target_state_id))

        return MealyStructure(initial=init, transitions=transitions)


def empty_json_to_null(response: httpx2.Response) -> None:
    if "0" == response.headers.get("content-length", "-1"):
        response._content = b"null"


if __name__ == "__main__":
    host_url = sys.argv[2] if len(sys.argv) > 2 else "http://localhost:8080"
    dot_output_base = os.path.join(sys.argv[3] if len(sys.argv) > 3 else "target", "learned_model")

    httpx_client = httpx2.Client(
        base_url=host_url,
        event_hooks={"response": [empty_json_to_null]},
    )

    with Client(base_url=host_url, raise_on_unexpected_status=True).set_httpx_client(httpx_client) as client:
        experiment = post_learner_mealy_experiment.sync(client=client,
                                                        body=LearnerExperimentInput(
                                                            model="mealy/CoffeeMealyMachine.dot",
                                                            model_format=Format.DOT,
                                                            eqo_config=EQOConfig(
                                                                oracles=[EQOracle.RANDOM_WP],
                                                                params=EQOParams(
                                                                    random_wp_method=RandomWpMethod(
                                                                        minimal_size=5,
                                                                        rnd_length=2,
                                                                        bound=1000,
                                                                        seed=0)))))

        print(f"Created experiment {experiment}", flush=True)

        alphabet = experiment.alphabet.symbols
        assert alphabet is not None

        sul = EndpointSUL(_client=client, _experiment=experiment)
        eq_oracle = EndpointEQO(_client=client, _experiment=experiment)

        learned_model = run_KV(
            alphabet=alphabet,
            sul=sul,
            eq_oracle=eq_oracle,
            automaton_type="mealy",
            print_level=1
        )

        print("Learning finished", flush=True)

        # 3. Save raw .dot file without rendering (no graphviz required)
        os.makedirs(os.path.dirname(os.path.abspath(dot_output_base)), exist_ok=True)
        save_automaton_to_file(learned_model, path=dot_output_base, file_type="dot")
        print(f"Saved learned automaton DOT file to {dot_output_base}.dot", flush=True)
