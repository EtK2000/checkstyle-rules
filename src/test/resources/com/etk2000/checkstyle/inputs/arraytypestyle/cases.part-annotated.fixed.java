// === case: annotated_base_dimension_multi_line_method_return ===
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target
// skip-reason: cannot move the brackets: a type-use annotation precedes them
@SuppressWarnings("unused")
class InputArrayTypeStyleAnnotatedBaseDimensionMultiLineMethodReturnSliceViolation {
	@Target(ElementType.TYPE_USE)
	@interface A {}

	int @A [] method()
			[] { return null; }
}
// === end ===