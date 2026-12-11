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
package de.learnlib.datastructure.discriminationtree.helper;

import java.util.Map;
import java.util.Map.Entry;

import de.learnlib.datastructure.discriminationtree.model.AbstractDiscriminationTree;
import de.learnlib.datastructure.discriminationtree.model.AbstractTemporaryIntrusiveDTNode;
import net.automatalib.visualization.VisualizationHelper;

/**
 * A {@link VisualizationHelper} for {@link AbstractDiscriminationTree discrimination trees} that use
 * {@link AbstractTemporaryIntrusiveDTNode}s.
 *
 * @param <N>
 *         node type
 * @param <D>
 *         output domain type
 */
public class IntrusiveDTVisualizationHelper<N extends AbstractTemporaryIntrusiveDTNode<?, ?, ?, ?, ?>, D>
        implements VisualizationHelper<N, Entry<D, N>> {

    @Override
    public boolean getNodeProperties(N node, Map<String, String> properties) {
        if (node.isLeaf()) {
            properties.put(NodeAttrs.SHAPE, NodeShapes.BOX);
            properties.put(NodeAttrs.LABEL, String.valueOf(node.getData()));
        } else {
            properties.put(NodeAttrs.LABEL, node.getDiscriminator().toString());
            if (!node.isTemp()) {
                properties.put(NodeAttrs.SHAPE, NodeShapes.OVAL);
            } else if (node.isBlockRoot()) {
                properties.put(NodeAttrs.SHAPE, NodeShapes.DOUBLEOCTAGON);
            } else {
                properties.put(NodeAttrs.SHAPE, NodeShapes.OCTAGON);
            }
        }

        return true;
    }

    @Override
    public boolean getEdgeProperties(N src, Entry<D, N> edge, N tgt, Map<String, String> properties) {
        properties.put(EdgeAttrs.LABEL, String.valueOf(edge.getValue().getParentOutcome()));
        return true;
    }
}
