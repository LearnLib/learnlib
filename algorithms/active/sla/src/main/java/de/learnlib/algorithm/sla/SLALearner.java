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
package de.learnlib.algorithm.sla;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

import de.learnlib.AccessSequenceTransformer;
import de.learnlib.LearnerStateTracker;
import de.learnlib.algorithm.LearningAlgorithm.MealyLearner;
import de.learnlib.algorithm.sla.abstraction.RefinementContext;
import de.learnlib.algorithm.sla.abstraction.SLAMealyMachine;
import de.learnlib.algorithm.sla.abstraction.TranslationTree;
import de.learnlib.oracle.MembershipOracle.MealyMembershipOracle;
import de.learnlib.query.DefaultQuery;
import net.automatalib.alphabet.Alphabet;
import net.automatalib.alphabet.SupportsGrowingAlphabet;
import net.automatalib.automaton.transducer.MealyMachine;
import net.automatalib.automaton.transducer.impl.CompactMealy;
import net.automatalib.word.Word;

/**
 *  Implementation of the state-local abstraction learning algorithm as described in the paper
 *  <a href="https://doi.org/10.1007/978-3-642-38088-4_9">Inferring Automata with State-local Alphabet Abstractions</a>
 *  by Malte Isberner, Falk Howar, and Bernhard Steffen.
 */
public class SLALearner<I, O> implements MealyLearner<I, O>, AccessSequenceTransformer<I>, SupportsGrowingAlphabet<I>, LearnerStateTracker {

    private final Alphabet<I> alphabet;
    private final MealyMembershipOracle<I, O> oracle;
    private final Set<Word<I>> prefixes; // short prefixes
    private final Map<Word<I>, Map<Word<I>, Word<O>>> rows;
    private final List<Word<I>> suffixes;
    private final Map<Word<I>, O> outputTable;
    private final Map<Word<I>, TranslationTree<I, O>> prefixToTree;
    private SLAMealyMachine<Integer, I, ?, O> hypothesis;
    private Function<Word<I>, Word<I>> accSeq;

    public SLALearner(Alphabet<I> alphabet, MealyMembershipOracle<I, O> oracle) {
        this.alphabet = alphabet;
        this.oracle = oracle;
        this.prefixes = new HashSet<>();
        this.rows = new HashMap<>();
        this.suffixes = new ArrayList<>();
        this.suffixes.add(Word.fromLetter(alphabet.getSymbol(0)));
        this.outputTable = new HashMap<>();
        this.prefixToTree = new HashMap<>();
    }

    @Override
    public void startLearning() {
        requireLearningProcessNotStarted();
        initTable();
        learnLoop();
    }

    @Override
    public MealyMachine<?, I, ?, O> getHypothesisModel() {
        requireLearningProcessStarted();
        return hypothesis;
    }

    private void initTable() {
        final Word<I> epsilon = Word.epsilon();
        addRow(epsilon);
        completeExistingRows();
        addShortPrefix(epsilon);
    }

    private void addMissingRows() {
        for (Entry<Word<I>, TranslationTree<I, O>> e : prefixToTree.entrySet()) {
            final Word<I> u = e.getKey();
            final TranslationTree<I, O> tree = e.getValue();
            for (I r : tree.getReps()) {
                addRow(u.append(r));
            }
        }
    }

    public void learnLoop() {
        do {
            addMissingRows();
            completeExistingRows();
        } while (findUnclosedRow());
        updateHypothesis();
        assert hypothesis.size() == prefixes.size();
    }

    private Optional<Word<I>> getShortPrefix(Word<I> prefix) {
        final Map<Word<I>, Word<O>> row = rows.get(prefix);
        return prefixes.stream().filter(p -> rows.get(p).equals(row)).findAny();
    }

    private boolean findUnclosedRow() {
        for (Word<I> prefix : rows.keySet()) {
            if (getShortPrefix(prefix).isEmpty()) {
                addShortPrefix(prefix);
                return true;
            }
        }

        return false;
    }

    private void completeExistingRows() {
        for (Entry<Word<I>, Map<Word<I>, Word<O>>> e : rows.entrySet()) {
            final Word<I> prefix = e.getKey();
            final Map<Word<I>, Word<O>> row = e.getValue();
            for (Word<I> suf : suffixes) {
                if (!row.containsKey(suf)) {
                    final Word<O> out = oracle.answerQuery(prefix.concat(suf));
                    final Word<O> outSuf = out.suffix(suf.length());
                    row.put(suf, outSuf);
                    if (!prefix.isEmpty()) {
                        final O outSym = out.prefix(prefix.length()).lastSymbol();
                        outputTable.put(prefix, outSym);
                    }
                }
            }
        }
    }

    private void addRow(Word<I> prefix) {
        rows.computeIfAbsent(prefix, p -> new HashMap<>());
    }

    private void addShortPrefix(Word<I> shortPrefix) {
        assert rows.containsKey(shortPrefix) && !prefixes.contains(shortPrefix);
        final TranslationTree<I, O> tree = createTree(shortPrefix);
        prefixes.add(shortPrefix);
        prefixToTree.put(shortPrefix, tree);
    }

    private TranslationTree<I, O> createTree(Word<I> prefix) {
        return new TranslationTree<>(prefix, alphabet.getSymbol(0), oracle);
    }

    private void updateHypothesis() {
        final CompactMealy<I, O> coreModel = new CompactMealy<>(alphabet);
        final Map<Word<I>, Integer> prefixToState = new HashMap<>();
        final Map<Integer, Word<I>> stateToPrefix = new HashMap<>();
        final Map<Integer, TranslationTree<I, O>> stateToTree = new HashMap<>();
        for (Entry<Word<I>, TranslationTree<I, O>> e : prefixToTree.entrySet()) {
            final Word<I> u = e.getKey();
            final TranslationTree<I, O> tree = e.getValue();
            final Integer state = coreModel.addState();
            prefixToState.put(u, state);
            stateToPrefix.put(state, u);
            stateToTree.put(state, tree);
            if (u.isEmpty()) {
                coreModel.setInitialState(state);
            }
        }

        for (Entry<Integer, TranslationTree<I, O>> e : stateToTree.entrySet()) {
            final Integer state = e.getKey();
            final Word<I> u = stateToPrefix.get(state);
            final TranslationTree<I, O> tree = e.getValue();
            for (I r : tree.getReps()) {
                final Word<I> ur = u.append(r);
                final Optional<Word<I>> sp = getShortPrefix(ur);
                assert sp.isPresent();
                final Integer dst = prefixToState.get(sp.get());
                assert dst != null;
                final O o = outputTable.get(ur);
                assert o != null;
                coreModel.setTransition(state, r, dst, o);
            }
        }

        hypothesis = new SLAMealyMachine<>(coreModel, stateToTree);
        accSeq = prefix -> stateToPrefix.get(hypothesis.getState(prefix));
    }

    @Override
    public boolean refineHypothesis(DefaultQuery<I, Word<O>> query) {
        requireLearningProcessStarted();
        assert query.isNormalized();
        final Word<I> cex = query.getInput();
        final Word<O> outRef = query.getOutput();
        final Word<O> outHyp = hypothesis.computeOutput(cex);
        if (outHyp.equals(outRef)) {
            return false;
        }

        refineSingle(cex);
        learnLoop();
        refineHypothesis(query); // recursively exhaust counterexample
        return true;
    }

    private void refineSingle(Word<I> cex) {
        // counterexample analysis according to subsection 3.4 in the paper
        for (int i = 0; i < cex.length(); i++) {
            final Word<I> p = cex.prefix(i);
            final Word<I> sp = accSeq.apply(p);
            final I sym = cex.getSymbol(i);
            final I rep = prefixToTree.get(sp).getRep(sym);
            final Word<I> suf = cex.subWord(i + 1);
            final Word<O> outSym = oracle.answerQuery(sp, suf.prepend(sym));
            final Word<O> outRep = oracle.answerQuery(sp, suf.prepend(rep));
            final boolean mismatch = !outRep.equals(outSym);
            if (mismatch) { // case 1
                prefixToTree.get(sp).refine(new RefinementContext<>(rep, sym, sp, suf, outRep, outSym));
                break;
            } else {
                final Word<I> pRep = p.append(rep);
                final Word<I> spRep = accSeq.apply(pRep);
                final Word<O> outRed = oracle.answerQuery(spRep, suf);
                final Word<O> outRef = outRep.suffix(suf.length());
                assert outRed.length() == outRef.length();
                if (!outRed.equals(outRef)) { // case 2
                    suffixes.add(suf);
                    break;
                }
            }

            assert i < cex.length() - 1;
        }
    }

    @Override
    public void addAlphabetSymbol(I i) {
        alphabet.asGrowingAlphabetOrThrowException().addSymbol(i);
    }

    @Override
    public Word<I> transformAccessSequence(Word<I> word) {
        requireLearningProcessStarted();
        return accSeq.apply(word);
    }

    @Override
    public boolean hasLearningProcessStarted() {
        return !rows.isEmpty();
    }
}
