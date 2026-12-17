package com.etk2000.checkstyle.inputs.preferimport;

import com.example.Alias;

@Alias(java.util.List.class)
class InputPreferImportIgnoredAnnotationsCustomSingleClean {}

@Alias({java.util.Set.class, java.util.Map.class})
class InputPreferImportIgnoredAnnotationsCustomArrayClean {}