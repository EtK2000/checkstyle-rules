package com.etk2000.checkstyle.inputs.preferbulkoperation.siblinghomonym;

import java.util.*;

class InputPreferBulkOperationSiblingHomonymClean {
	void addAll(ArrayList target, Collection<String> source) {
		for (var item : source)
			target.add(item);
	}

	void addArray(List<String> target, String[] source) {
		for (var item : source)
			target.add(item);
	}

	void addFrom(List<String> target, ArrayList source) {
		for (var item : source)
			target.add(item);
	}

	void copy(int[] dst, int[] src) {
		for (var i = 0; i < src.length; ++i)
			dst[i] = src[i];
	}

	void fill(int[] arr) {
		for (var i = 0; i < arr.length; ++i)
			arr[i] = 0;
	}
}