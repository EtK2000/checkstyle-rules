package com.etk2000.checkstyle.inputs.preferbulkoperation.siblinghomonym;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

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