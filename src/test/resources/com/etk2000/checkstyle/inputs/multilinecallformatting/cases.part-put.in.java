package com.etk2000.checkstyle.inputs.multilinecallformatting;

// === case: computeifabsent_braceless_lambda_not_exempt ===
// imports: java.util.Map
class InputMultilineCallComputeIfAbsentBracelessLambdaNotExemptSliceViolation {
	Map<String, String> cache;

	void m() {
		cache.computeIfAbsent("k", x -> // violation: Multi-line call/signature must not have arguments on the opening paren line.
				x.trim()); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: computeifabsent_dotted_key_not_on_opening ===
// imports: java.util.Map
class InputMultilineCallComputeIfAbsentDottedKeyNotOnOpeningSliceViolation {
	Map<String, String> cache;

	void m() {
		cache.computeIfAbsent( // violation: Inline block argument must start on the opening paren line.
				"k", x -> {
					System.out.println(x);
				}
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}
}
// === end ===

// === case: computeifabsent_key_comment_infeasible_generic_closing ===
// imports: java.util.Map
class InputMultilineCallComputeIfAbsentKeyCommentInfeasibleGenericClosingSliceViolation {
	Map<String, String> cache;

	void m() {
		cache.computeIfAbsent(
				"k", // note
				k -> {
					System.out.println(k);
				}); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: computeifabsent_key_not_on_opening ===
// imports: java.util.function.Consumer
class InputMultilineCallComputeIfAbsentKeyNotOnOpeningSliceViolation {
	void computeIfAbsent(Object a, Consumer<Integer> c) {
	}

	void m() {
		computeIfAbsent( // violation: Inline block argument must start on the opening paren line.
				"k", x -> {
					System.out.println(x);
				}
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}
}
// === end ===

// === case: computeifabsent_key_not_on_opening_only ===
// imports: java.util.Map
class InputMultilineCallComputeIfAbsentKeyNotOnOpeningOnlySliceViolation {
	Map<String, String> cache;

	void m() {
		cache.computeIfAbsent( // violation: Inline block argument must start on the opening paren line.
				"k", x -> {
					System.out.println(x);
				});
	}
}
// === end ===

// === case: computeifabsent_lambda_not_on_closing ===
// imports: java.util.function.Consumer
class InputMultilineCallComputeIfAbsentLambdaNotOnClosingSliceViolation {
	void computeIfAbsent(Object a, Consumer<Integer> c) {
	}

	void m() {
		computeIfAbsent("k", x -> {
			System.out.println(x);
		}
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}
}
// === end ===

// === case: computeifabsent_method_ref_not_exempt ===
// imports: java.util.Map
class InputMultilineCallComputeIfAbsentMethodRefNotExemptSliceViolation {
	Map<String, String> cache;

	void m() {
		cache.computeIfAbsent("k", String::trim // violation: Multi-line call/signature must not have arguments on the opening paren line.
		);
	}
}
// === end ===

// === case: computeifabsent_three_args_not_exempt ===
// imports: java.util.function.Consumer
class InputMultilineCallComputeIfAbsentThreeArgsNotExemptSliceViolation {
	void computeIfAbsent(Object a, Object b, Consumer<Integer> c) {
	}

	void m() {
		computeIfAbsent("k", "v", x -> { // violation: Multi-line call/signature must not have arguments on the opening paren line.
			System.out.println(x);
		}); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: computeifabsent_type_witness_not_on_opening ===
// imports: java.util.Map
class InputMultilineCallComputeIfAbsentTypeWitnessNotOnOpeningSliceViolation {
	Map<String, String> cache;

	void m() {
		cache.<String>computeIfAbsent( // violation: Inline block argument must start on the opening paren line.
				"k", x -> {
					System.out.println(x);
				}
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}
}
// === end ===

// === case: computeifabsent_variable_not_exempt ===
// imports: java.util.Map
// imports: java.util.function.Function
class InputMultilineCallComputeIfAbsentVariableNotExemptSliceViolation {
	Function<String, String> factory;
	Map<String, String> cache;

	void m() {
		cache.computeIfAbsent("k", factory // violation: Multi-line call/signature must not have arguments on the opening paren line.
		);
	}
}
// === end ===

// === case: computeifpresent_two_arg_lambda_not_exempt ===
// imports: java.util.Map
class InputMultilineCallComputeIfPresentTwoArgLambdaNotExemptSliceViolation {
	Map<String, String> cache;

	void m() {
		cache.computeIfPresent("k", (k, v) -> { // violation: Multi-line call/signature must not have arguments on the opening paren line.
			System.out.println(v);
		}); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: put_anon_class_not_on_closing ===
// imports: java.util.Map
class InputMultilineCallPutAnonClassNotOnClosingSliceViolation {
	Map<String, String> cache;

	void m() {
		cache.put("k", new Runnable() {
			public void run() {
			}
		}
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}
}
// === end ===

// === case: put_bare_new_not_on_closing ===
// imports: java.util.Map
// imports: org.json.JSONObject
class InputMultilineCallPutBareNewNotOnClosingSliceViolation {
	Map<String, String> cache;

	void m() {
		cache.put("k", new JSONObject(
				"x"
		)
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}
}
// === end ===

// === case: put_bare_no_receiver_not_on_closing ===
// imports: java.util.function.Consumer
class InputMultilineCallPutBareNoReceiverNotOnClosingSliceViolation {
	void m() {
		put("k", x -> {
			System.out.println(x);
		}
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}

	void put(Object a, Consumer<Integer> c) {
	}
}
// === end ===

// === case: put_braced_lambda_not_on_closing ===
// imports: java.util.Map
class InputMultilineCallPutBracedLambdaNotOnClosingSliceViolation {
	Map<String, String> cache;

	void m() {
		cache.put("k", x -> {
			System.out.println(x);
		}
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}
}
// === end ===

// === case: put_braceless_lambda_closing_on_body_line ===
// imports: java.util.Map
class InputMultilineCallPutBracelessLambdaClosingOnBodyLineSliceViolation {
	Map<String, String> cache;

	void m() {
		cache.put("k", v ->
				System.out.println(v)); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: put_chained_constructor_closing_on_chain_line ===
// imports: java.util.Map
// imports: org.json.JSONObject
class InputMultilineCallPutChainedConstructorClosingOnChainLineSliceViolation {
	Map<String, String> cache;

	void m() {
		cache.put("k", new JSONObject()
				.put("a", 1)
				.put("b", 2)); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: put_chained_constructor_key_not_on_opening ===
// imports: java.util.Map
// imports: org.json.JSONObject
class InputMultilineCallPutChainedConstructorKeyNotOnOpeningSliceViolation {
	Map<String, String> cache;

	void m() {
		cache.put( // violation: Inline block argument must start on the opening paren line.
				"k", new JSONObject()
						.put("a", 1)
						.put("b", 2)
		);
	}
}
// === end ===

// === case: put_key_comment_on_value_head_line ===
// imports: java.util.Map
// imports: org.json.JSONObject
class InputMultilineCallPutKeyCommentOnValueHeadLineSliceViolation {
	Map<String, String> cache;

	void m() {
		cache.put( // violation: Inline block argument must start on the opening paren line.
				"k",
				new JSONObject() // note
						.put("a", 1)
						.put("b", 2)
		);
	}
}
// === end ===

// === case: put_key_infeasible_comment_closing ===
// imports: java.util.Map
// imports: org.json.JSONObject
class InputMultilineCallPutKeyInfeasibleCommentClosingSliceViolation {
	Map<String, String> cache;

	void m() {
		cache.put(
				"k", // note
				new JSONObject()
						.put("a", 1)
						.put("b", 2)); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: put_key_infeasible_comment_closing_nested ===
// imports: java.util.Map
// imports: org.json.JSONObject
class InputMultilineCallPutKeyInfeasibleCommentClosingNestedSliceViolation {
	Map<String, String> cache;

	void m() {
		if (cache != null) {
			cache.put(
					"k", // note
					new JSONObject()
							.put("a", 1)
							.put("b", 2)); // violation: Multi-line call/signature must not have arguments on the closing paren line.
		}
	}
}
// === end ===

// === case: put_key_infeasible_length_closing ===
// imports: java.util.Map
// imports: org.json.JSONObject
class InputMultilineCallPutKeyInfeasibleLengthClosingSliceViolation {
	Map<String, String> cache;

	void m() {
		cache.put(
				"aKeyNameLongEnoughToPushTheCollapsedFormPastOneHundredTwentyColumnsWithRoom",
				new JSONObject().put("k", 1)); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: put_key_masked_slashslash_string ===
// imports: java.util.Map
// imports: org.json.JSONObject
class InputMultilineCallPutKeyMaskedSlashslashStringSliceViolation {
	Map<String, String> cache;

	void m() {
		cache.put( // violation: Inline block argument must start on the opening paren line.
				"a // b",
				new JSONObject()
						.put("x", 1)
						.put("y", 2)
		);
	}
}
// === end ===

// === case: put_key_not_on_opening_blockcomment_value ===
// imports: java.util.Map
class InputMultilineCallPutKeyNotOnOpeningBlockCommentValueSliceViolation {
	Map<String, String> cache;

	void m() {
		cache.put( // violation: Inline block argument must start on the opening paren line.
				"k", () -> {
					/* line1
					line2 */
					System.out.println("x");
				});
	}
}
// === end ===

// === case: put_key_not_on_opening_braced_lambda ===
// imports: java.util.Map
class InputMultilineCallPutKeyNotOnOpeningBracedLambdaSliceViolation {
	Map<String, String> cache;

	void m() {
		cache.put( // violation: Inline block argument must start on the opening paren line.
				"k", x -> {
					System.out.println(x);
				}
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}
}
// === end ===

// === case: put_key_not_on_opening_only ===
// imports: java.util.Map
class InputMultilineCallPutKeyNotOnOpeningOnlySliceViolation {
	Map<String, String> cache;

	void m() {
		cache.put( // violation: Inline block argument must start on the opening paren line.
				"k", x -> {
					System.out.println(x);
				});
	}
}
// === end ===

// === case: put_key_not_on_opening_textblock_tail_value ===
// imports: java.util.Map
class InputMultilineCallPutKeyNotOnOpeningTextBlockTailValueSliceViolation {
	Map<String, String> cache;

	void m() {
		cache.put( // violation: Inline block argument must start on the opening paren line.
				"k", () -> {
					return """
							text"""; });
	}
}
// === end ===

// === case: put_key_not_on_opening_textblock_value ===
// imports: java.util.Map
class InputMultilineCallPutKeyNotOnOpeningTextBlockValueSliceViolation {
	Map<String, String> cache;

	void m() {
		cache.put( // violation: Inline block argument must start on the opening paren line.
				"k", () -> {
					return """
							hello
							""";
				});
	}
}
// === end ===

// === case: put_key_own_line_chained_value ===
// imports: java.util.Map
// imports: org.json.JSONObject
class InputMultilineCallPutKeyOwnLineChainedValueSliceViolation {
	Map<String, String> cache;

	void m() {
		cache.put( // violation: Inline block argument must start on the opening paren line.
				"productCharacteristics",
				new JSONObject().put("shortSavingDepositName", "monthly")
		);
	}
}
// === end ===

// === case: put_key_own_line_chained_value_exactly_120 ===
// imports: java.util.Map
// imports: org.json.JSONObject
class InputMultilineCallPutKeyOwnLineChainedValueExactly120SliceViolation {
	Map<String, String> cache;

	void m() {
		cache.put( // violation [maxLineLength>=120]: Inline block argument must start on the opening paren line.
				"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
				new JSONObject().put("bbbbbbbbbbbbbbbbbbbb", "cccccccc")
		);
	}
}
// === end ===

// === case: put_key_own_line_multiline_chained_value ===
// imports: java.util.Map
// imports: org.json.JSONObject
class InputMultilineCallPutKeyOwnLineMultilineChainedValueSliceViolation {
	Map<String, String> cache;

	void m() {
		cache.put( // violation: Inline block argument must start on the opening paren line.
				"estValueOfOptionsFVData",
				new JSONObject()
						.put("ilsValue", 1)
						.put("value", 2)
		);
	}
}
// === end ===

// === case: put_key_own_line_new_jsonarray_value ===
// imports: org.json.JSONArray
// imports: org.json.JSONObject
class InputMultilineCallPutKeyOwnLineNewJsonArrayValueSliceViolation {
	void m() {
		new JSONObject().put( // violation: Inline block argument must start on the opening paren line.
				"tiles",
				new JSONArray().put(new JSONObject()
						.put("source", "trading")
						.put("kind", "fx")
				)
		);
	}
}
// === end ===

// === case: put_method_ref_not_exempt ===
// imports: java.util.Map
class InputMultilineCallPutMethodRefNotExemptSliceViolation {
	Map<String, String> cache;

	void m() {
		cache.put("k", String::trim // violation: Multi-line call/signature must not have arguments on the opening paren line.
		);
	}
}
// === end ===

// === case: put_nested_key_not_on_opening ===
// imports: java.util.Map
// imports: org.json.JSONObject
class InputMultilineCallPutNestedKeyNotOnOpeningSliceViolation {
	Map<String, String> cache;

	void m() {
		cache.put( // violation: Inline block argument must start on the opening paren line.
				"View", new JSONObject().put("id", 1)
		);
	}
}
// === end ===

// === case: put_new_jsonobject_block_comment_mid ===
// imports: org.json.JSONObject
class InputMultilineCallPutNewJsonObjectBlockCommentMidSliceViolation {
	void m() {
		new JSONObject() /* note */
				.put("k", 1); // violation: Simple 'new JSONObject().put(...)' that fits must be on one line.
	}
}
// === end ===

// === case: put_new_jsonobject_comment_on_last_line ===
// imports: org.json.JSONObject
class InputMultilineCallPutNewJsonObjectCommentOnLastLineSliceViolation {
	void m() {
		new JSONObject()
				.put("k", 1); // note // violation: Simple 'new JSONObject().put(...)' that fits must be on one line.
	}
}
// === end ===

// === case: put_new_jsonobject_declaration_mid_comment ===
// imports: org.json.JSONObject
class InputMultilineCallPutNewJsonObjectDeclarationMidCommentSliceViolation {
	void m() {
		final var json = new JSONObject() // note
				.put("k", 1);
		System.out.println(json);
	}
}
// === end ===

// === case: put_new_jsonobject_exactly_120 ===
// imports: org.json.JSONObject
class InputMultilineCallPutNewJsonObjectExactly120SliceViolation {
	void m() {
		new JSONObject()
				.put("kkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkk", 1); // violation [maxLineLength>=120]: Simple 'new JSONObject().put(...)' that fits must be on one line.
	}
}
// === end ===

// === case: put_new_jsonobject_nested_single_split ===
// imports: java.util.Map
// imports: org.json.JSONObject
class InputMultilineCallPutNewJsonObjectNestedSingleSplitSliceViolation {
	Map<String, String> cache;

	void m() {
		cache.put("View", new JSONObject()
				.put("Account", new JSONObject()
						.put("id", 1) // violation: Simple 'new JSONObject().put(...)' that fits must be on one line.
				)
		);
	}
}
// === end ===

// === case: put_new_jsonobject_same_line_receiver_closing ===
// imports: org.json.JSONObject
class InputMultilineCallPutNewJsonObjectSameLineReceiverClosingSliceViolation {
	void m() {
		new JSONObject().put(
				"key",
				"value"); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: put_new_jsonobject_single_split ===
// imports: java.util.Map
// imports: org.json.JSONObject
class InputMultilineCallPutNewJsonObjectSingleSplitSliceViolation {
	Map<String, String> cache;

	void m() {
		cache.put("k", new JSONObject()
				.put("a", 1) // violation: Simple 'new JSONObject().put(...)' that fits must be on one line.
		);
	}
}
// === end ===

// === case: put_new_jsonobject_text_block_value ===
// imports: org.json.JSONObject
class InputMultilineCallPutNewJsonObjectTextBlockValueSliceViolation {
	void m() {
		new JSONObject().put(
				"k",
				"""
				text"""); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: put_new_jsonobject_trailing_comment ===
// imports: org.json.JSONObject
class InputMultilineCallPutNewJsonObjectTrailingCommentSliceViolation {
	void m() {
		new JSONObject() // note
				.put("k", 1);
	}
}
// === end ===

// === case: put_new_jsonobject_value_types ===
// imports: org.json.JSONObject
class InputMultilineCallPutNewJsonObjectValueTypesSliceViolation {
	Object arg;

	void m() {
		new JSONObject()
				.put("k", "str"); // violation: Simple 'new JSONObject().put(...)' that fits must be on one line.
		new JSONObject()
				.put("k", 'c'); // violation: Simple 'new JSONObject().put(...)' that fits must be on one line.
		new JSONObject()
				.put("k", 1L); // violation: Simple 'new JSONObject().put(...)' that fits must be on one line.
		new JSONObject()
				.put("k", 1.5); // violation: Simple 'new JSONObject().put(...)' that fits must be on one line.
		new JSONObject()
				.put("k", 1.5f); // violation: Simple 'new JSONObject().put(...)' that fits must be on one line.
		new JSONObject()
				.put("k", true); // violation: Simple 'new JSONObject().put(...)' that fits must be on one line.
		new JSONObject()
				.put("k", false); // violation: Simple 'new JSONObject().put(...)' that fits must be on one line.
		new JSONObject()
				.put("k", null); // violation: Simple 'new JSONObject().put(...)' that fits must be on one line.
		new JSONObject()
				.put("k", arg); // violation: Simple 'new JSONObject().put(...)' that fits must be on one line.
		new JSONObject()
				.put("k", System.out); // violation: Simple 'new JSONObject().put(...)' that fits must be on one line.
		new JSONObject()
				.put("k", -1); // violation: Simple 'new JSONObject().put(...)' that fits must be on one line.
		new JSONObject()
				.put("k", +1); // violation: Simple 'new JSONObject().put(...)' that fits must be on one line.
		new JSONObject()
				.put("k", - -1); // violation: Simple 'new JSONObject().put(...)' that fits must be on one line.
		new JSONObject()
				.put("k", hashCode()); // violation: Simple 'new JSONObject().put(...)' that fits must be on one line.
		new JSONObject()
				.put("k", arg.hashCode()); // violation: Simple 'new JSONObject().put(...)' that fits must be on one line.
	}
}
// === end ===

// === case: put_non_inline_block_value_not_exempt ===
// imports: java.util.Map
class InputMultilineCallPutNonInlineBlockValueNotExemptSliceViolation {
	Map<String, String> cache;

	void m() {
		cache.put("k", other( // violation: Multi-line call/signature must not have arguments on the opening paren line.
				"v"
		)); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}

	Object other(Object a) {
		return a;
	}
}
// === end ===

// === case: put_putall_not_exempt ===
// imports: java.util.Map
// imports: org.json.JSONObject
class InputMultilineCallPutAllNotExemptSliceViolation {
	Map<String, String> cache;

	void m() {
		cache.putAll("k", new JSONObject() // violation: Multi-line call/signature must not have arguments on the opening paren line.
				.put("a", 1)
				.put("b", 2)
		);
	}
}
// === end ===

// === case: put_putifabsent_not_exempt ===
// imports: java.util.Map
// imports: org.json.JSONObject
class InputMultilineCallPutIfAbsentNotExemptSliceViolation {
	Map<String, String> cache;

	void m() {
		cache.putIfAbsent("k", new JSONObject() // violation: Multi-line call/signature must not have arguments on the opening paren line.
				.put("a", 1)
				.put("b", 2)
		);
	}
}
// === end ===

// === case: put_special_method_not_on_closing ===
// imports: java.util.List
// imports: java.util.Map
class InputMultilineCallPutSpecialMethodNotOnClosingSliceViolation {
	Map<String, String> cache;

	void m() {
		cache.put("k", List.of(
				1, 2, 3
		)
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}
}
// === end ===

// === case: put_three_args_not_exempt ===
// imports: java.util.Map
class InputMultilineCallPutThreeArgsNotExemptSliceViolation {
	Map<String, String> cache;

	void m() {
		cache.put("k", "extra", x -> { // violation: Multi-line call/signature must not have arguments on the opening paren line.
			System.out.println(x);
		}); // violation: Multi-line call/signature must not have arguments on the closing paren line.
	}
}
// === end ===

// === case: put_type_witness_key_not_on_opening ===
// imports: java.util.Map
class InputMultilineCallPutTypeWitnessKeyNotOnOpeningSliceViolation {
	Map<String, String> cache;

	void m() {
		cache.<String>put( // violation: Inline block argument must start on the opening paren line.
				"k", x -> {
					System.out.println(x);
				}
		); // violation: Inline block argument's closing brace/paren must be on the closing paren line.
	}
}
// === end ===