package com.etk2000.checkstyle.inputs.preferimport;

@InputPreferImportWideAnnotationArray.Types({java.util.List.class})
class InputPreferImportWideAnnotationArray {
	@interface Types {
		Class<?>[] value();
	}
}