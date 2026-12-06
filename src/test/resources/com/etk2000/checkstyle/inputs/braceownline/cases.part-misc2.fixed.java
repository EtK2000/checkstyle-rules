package com.etk2000.checkstyle.inputs.braceownline;

// === case: lambda_var_params ===
// imports: java.util.Map
class InputBraceOwnLineLambdaVarParamsSliceViolation {
	void m(Map<String, String> map) {
		map.forEach((k, v) -> {
			System.out.println(k);
			System.out.println(v);
		});
	}
}
// === end ===