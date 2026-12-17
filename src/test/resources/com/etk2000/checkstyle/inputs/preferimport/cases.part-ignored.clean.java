package com.etk2000.checkstyle.inputs.preferimport;

import com.etk2000.jia.Import;
import com.etk2000.jia.Imports;

@Import(type = java.util.List.class, as = "UtilList")
class InputPreferImportIgnoredClassLevelClean {}

@Imports({@Import(type = java.util.Set.class, as = "A"), @Import(type = java.util.Map.class, as = "B")})
class InputPreferImportIgnoredImportsArrayClean {}

@Imports(@Import(type = java.util.Deque.class, as = "D"))
class InputPreferImportIgnoredImportsSingleClean {}

@InputPreferImportIgnoredWrapperClean(@Import(type = java.util.Scanner.class, as = "S"))
class InputPreferImportIgnoredInsideWrapperClean {}

@Import(type = java.util.Optional.class, as = "O")
@Import(type = java.util.Locale.class, as = "Loc")
class InputPreferImportIgnoredRepeatedClean {}

@interface InputPreferImportIgnoredWrapperClean {
	Import value();
}