// === case: lambda_param_final ===
// imports: java.util.List
class InputNoFinalParametersLambdaParamFinalSliceViolation {
	void lambdaWithFinal(List<String> list) {
		list.sort((a, b) -> a.compareTo(b));
	}
}
// === end ===