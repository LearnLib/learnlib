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

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import de.learnlib.oracle.MembershipOracle.MealyMembershipOracle;
import net.automatalib.word.Word;

/**
 * A node slot never changes its position relative to the root.
 * As the tree grows new leaves, a slot always points to the same position.
 */
public class NodeSlot<I> {

    public Node<I> elem;

    public NodeSlot(Node<I> elem) {
        this.elem = elem;
        if (elem instanceof Leaf<I> l) {
            l.slot = this;
        }
    }

    @FunctionalInterface
    public interface Node<I> {
        Collection<I> getRepresentatives();
    }

    public static class Separator<I, O> implements Node<I> {

        private final Word<I> suffix;
        private final Word<O> outRef;
        private final NodeSlot<I> equalNext;
        private final NodeSlot<I> otherNext;

        public Separator(Word<I> suffix, Word<O> outRef, Leaf<I> equalNext, Leaf<I> otherNext) {
            this.suffix = suffix;
            this.outRef = outRef;
            this.equalNext = new NodeSlot<>(equalNext);
            this.otherNext = new NodeSlot<>(otherNext);
        }

        @Override
        public final Collection<I> getRepresentatives() {
            final Set<I> reps = new HashSet<>();
            getChildren().forEach(c -> reps.addAll(c.elem.getRepresentatives()));
            return reps;
        }

        public final NodeSlot<I> computeNext(MealyMembershipOracle<I, O> oracle, Word<I> prefix, I sym) {
            final Word<O> out = oracle.answerQuery(prefix, suffix.prepend(sym));
            return getChild(out);
        }

        private NodeSlot<I> getChild(Word<O> out) {
            return out.equals(outRef) ? equalNext : otherNext;
        }

        private Collection<NodeSlot<I>> getChildren() {
            return Arrays.asList(equalNext, otherNext);
        }
    }

    public static class Leaf<I> implements Node<I> {

        public NodeSlot<I> slot;
        public final I rep;

        public Leaf(I rep) {
            this.rep = rep;
        }

        @Override
        public Collection<I> getRepresentatives() {
            return Collections.singleton(rep);
        }
    }
}
