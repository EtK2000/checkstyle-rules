package com.etk2000.checkstyle.inputs.preferspecificapi;

import java.util.*;

/** Checked after {@code siblinghomonym/cases.clean.java}, whose sibling {@code LinkedList.java} is not beside it. */
class InputOnDemandLinkedListAfterSiblingHomonym {
	Object first(LinkedList<String> list) {
		return list.get(0);
	}
}