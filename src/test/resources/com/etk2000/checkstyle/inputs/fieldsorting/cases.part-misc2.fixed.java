package com.etk2000.checkstyle.inputs.fieldsorting;

// === case: region_marker_hash_near_miss_reorders ===
class InputFieldSortingRegionMarkerHashNearMissReordersSliceViolation {
	// #regional default
	private int alpha, zeta;
}
// === end ===

// === case: typeargannotation_empty_parens ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.List
@Target(ElementType.TYPE_USE)
@interface TAnnA {}

@Target(ElementType.TYPE_USE)
@interface TAnnB {}

class InputFieldSortingTypeArgAnnotationEmptyParensSliceViolation {
	List<@TAnnA String> aField;
	List<@TAnnB String> bField;
}
// === end ===

// === case: typeargannotation_explicit_value_keyword ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.List
@Target(ElementType.TYPE_USE)
@interface TAnnParam {
	int value() default 0;
}

class InputFieldSortingTypeArgAnnotationExplicitValueKeywordSliceViolation {
	List<@TAnnParam(1) String> lower;
	List<@TAnnParam(2) String> higher;
}
// === end ===

// === case: typeargannotation_qualified ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// imports: java.util.Set
@Target(ElementType.TYPE_USE)
@interface TAnnA {}

@SuppressWarnings("PreferImport")
class InputFieldSortingTypeArgAnnotationQualifiedSliceViolation {
	Set<String> plain;
	Set<@TAnnA String> annotated;
}
// === end ===