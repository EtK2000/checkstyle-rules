package com.etk2000.checkstyle.inputs.preferbulkoperation.siblinghomonym;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * The sibling {@code ArrayList.java}, {@code Arrays.java} and {@code Collections.java} in this
 * directory take those names ahead of an on-demand import, but a single-type import names the JDK
 * class outright (JLS 7.5.1), so every loop here is reported. The sibling {@code System.java} has
 * its counterpart inline in {@code PreferBulkOperationCheckTest}: a single-type import of
 * {@code java.lang.System} is one the project's lint rejects as redundant.
 */
class InputExplicitImportBeatsSiblingHomonym {
	void addAll(ArrayList<String> target, Collection<String> source) {
		for (var item : source)
			target.add(item);
	}

	void addArray(List<String> target, String[] source) {
		for (var item : source)
			target.add(item);
	}

	void addFrom(List<String> target, ArrayList<String> source) {
		for (var item : source)
			target.add(item);
	}

	void fill(int[] arr) {
		for (var i = 0; i < arr.length; ++i)
			arr[i] = 0;
	}

	void reverse(List<String> names) {
		Collections.reverse(names);
	}

	void sort(int[] values) {
		Arrays.sort(values);
	}
}