package com.etk2000.checkstyle.inputs.preferimport;

import com.foo.*;

class InputPreferImportHomonymNonFqnNameClean {
	void use(Holder.Leaf nested, com.b.Leaf other) {}
}