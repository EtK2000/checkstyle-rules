package com.etk2000.checkstyle.ast;

import com.puppycrawl.tools.checkstyle.api.DetailAST;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * The nodes of {@code top}'s subtree by position, so {@link AstQuery#findNodeAt} answers from a
 * lookup instead of walking the whole tree on every call. Each line keeps its nodes in the pre-order
 * the walk visits them, so a predicate is offered the same nodes in the same order and the first one
 * passing is the walk's answer. Valid only while the tree is unchanged.
 */
final class NodePositionIndex {
	@Nonnull
	private final DetailAST top;
	// built on the first lookup rather than up front: most registered trees are never asked about a
	// position. Keyed by line alone because an imaginary node computes its column from its children
	// on every call, so reading every node's column up front would cost about ten walks
	@Nullable
	private Map<Integer, List<DetailAST>> nodesOnLine;

	NodePositionIndex(@Nonnull DetailAST top) {
		this.top = top;
	}

	/**
	 * Pre-order by sibling and parent links, which needs no stack however deep the tree is and never
	 * leaves {@code top}'s subtree for one of its siblings.
	 */
	@CheckReturnValue
	@Nonnull
	private Map<Integer, List<DetailAST>> build() {
		final var built = new HashMap<Integer, List<DetailAST>>();
		var node = top;
		while (node != null) {
			built.computeIfAbsent(node.getLineNo(), lineNo -> new ArrayList<>()).add(node);
			if (node.getFirstChild() != null)
				node = node.getFirstChild();
			else {
				while (node != top && node.getNextSibling() == null)
					node = node.getParent();
				node = node == top ? null : node.getNextSibling();
			}
		}
		return built;
	}

	/** {@link AstQuery#findNodeAt}'s answer, including its {@code line + 1} overflow. */
	@CheckReturnValue
	@Nullable
	DetailAST find(int line, int column, @Nonnull Predicate<DetailAST> predicate) {
		if (nodesOnLine == null)
			nodesOnLine = build();
		final var candidates = nodesOnLine.get(line + 1);
		if (candidates == null)
			return null;
		for (var candidate : candidates) {
			if (candidate.getColumnNo() == column && predicate.test(candidate))
				return candidate;
		}
		return null;
	}

	@CheckReturnValue
	@Nonnull
	DetailAST top() {
		return top;
	}
}