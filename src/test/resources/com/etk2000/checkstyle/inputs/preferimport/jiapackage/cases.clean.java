package com.etk2000.jia;

@Import(type = java.util.List.class, as = "L")
class InputPreferImportIgnoredSamePackageClean {}

@Imports({@Import(type = java.util.Set.class, as = "A"), @Import(type = java.util.Map.class, as = "B")})
class InputPreferImportIgnoredSamePackageImportsClean {}