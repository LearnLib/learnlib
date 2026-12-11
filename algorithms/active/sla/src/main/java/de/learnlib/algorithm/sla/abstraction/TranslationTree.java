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
package de.learnlib.algorithm.sla.abstraction;

import java.util.HashMap;
import java.util.Map;

import de.learnlib.algorithm.sla.abstraction.NodeSlot.Leaf;
import de.learnlib.algorithm.sla.abstraction.NodeSlot.Separator;
import de.learnlib.oracle.MembershipOracle.MealyMembershipOracle;
import net.automatalib.alphabet.Alphabet;
import net.automatalib.alphabet.impl.ArrayAlphabet;
import net.automatalib.alphabet.impl.MapAlphabet;
import net.automatalib.word.Word;

public class TranslationTree<I, O> {

    private final MealyMembershipOracle<I, O> oracle;
    private final Word<I> prefix;
    private final NodeSlot<I> root;
    private final Map<I, NodeSlot<I>> cache;
    private Alphabet<I> reps;

    public TranslationTree(Word<I> prefix,
                           I rootSym,
                           MealyMembershipOracle<I, O> oracle) {
        this.prefix = prefix;
        this.oracle = oracle;
        root = new NodeSlot<>(new Leaf<>(rootSym));
        cache = new HashMap<>();
        reps = new ArrayAlphabet<>(rootSym);
    }

    public Alphabet<I> getReps() {
        return reps;
    }

    public I getRep(I sym) {
        return lookup(sym).rep;
    }

    public void refine(RefinementContext<I, O> rc) {
        assert !rc.sym().equals(rc.rep());
        assert getRep(rc.sym()).equals(rc.rep());
        updateMapping(rc);
        assert getRep(rc.sym()).equals(rc.sym());
    }

    private void updateMapping(RefinementContext<I, O> rc) {
        final Leaf<I> leafOld = lookup(rc.rep());
        final Leaf<I> leafNew = new Leaf<>(rc.sym());
        leafOld.slot.elem = new Separator<>(rc.suffix(), rc.outRep(), leafOld, leafNew);
        reps = new MapAlphabet<>(root.elem.getRepresentatives());
    }

    /**
     * To avoid redundant queries, lookups are cached.
     * Since the tree only grows by splitting leaves,
     * we use node slots for caching.
     */
    private Leaf<I> lookup(I sym) {
        return subtreeLookup(sym, cache.getOrDefault(sym, root));
    }

    private Leaf<I> subtreeLookup(I sym, NodeSlot<I> subRoot) {
        if (subRoot == null) {
            return null;
        } else if (subRoot.elem instanceof Leaf) {
            cache.put(sym, subRoot);
            return (Leaf<I>) subRoot.elem;
        }

        final Separator<I, O> sep = (Separator<I, O>) subRoot.elem;
        return subtreeLookup(sym, sep.computeNext(oracle, prefix, sym));
    }
}
