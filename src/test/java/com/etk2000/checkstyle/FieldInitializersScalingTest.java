package com.etk2000.checkstyle;

import static com.etk2000.checkstyle.ScalingAssertions.assertScalesLinearly;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etk2000.checkstyle.FieldInitializers.BodyOrder;
import com.etk2000.checkstyle.FieldInitializers.Kind;
import com.etk2000.checkstyle.work.WorkCounter;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class FieldInitializersScalingTest {
	@Scaling
	@Test
	public void testAnonymousClassBoundScalesLinearly() throws Exception {
		assertScalesLinearly(
				500,
				4000,
				size -> {
					final var lines = new ArrayList<>(List.of(
							"class T {", "Object anon = new Object() {};", "int f0 = anon.hashCode();"
					));
					for (var i = 1; i < size; ++i)
						lines.add("int f" + i + " = f" + (i - 1) + " + 1;");
					lines.add("}");
					return FieldInitializersTest.fieldsOf(lines.toArray(String[]::new));
				},
				(size, fields) -> {
					final var start = WorkCounter.count();
					assertEquals(size + 1, FieldSortingCheck.anonymousClassBound(fields).size());
					return WorkCounter.count() - start;
				}
		);
	}

	@Scaling
	@Test
	public void testDependenciesOfAWideTableScaleLinearly() throws Exception {
		assertScalesLinearly(
				250,
				2000,
				size -> {
					final var table = new StringBuilder("static final Object[] TABLE = {");
					for (var i = 0; i < size; ++i)
						table.append(i == 0 ? "" : ", ").append("K.A").append(i).append(", a").append(i);
					return FieldInitializersTest.fieldsOf(
							"class T {", table.append("};").toString(), "static Object a0;", "}"
					);
				},
				(size, fields) -> {
					final var start = WorkCounter.count();
					assertEquals(Map.of("TABLE", Set.of("a0")), FieldSortingCheck.fieldDependencies(fields));
					return WorkCounter.count() - start;
				}
		);
	}

	@Scaling
	@Test
	public void testEnumConstantsClassifyInLinearWork() throws Exception {
		assertScalesLinearly(
				250,
				2000,
				size -> {
					final var lines = new ArrayList<>(List.of("enum Code {"));
					for (var i = 0; i < size; ++i)
						lines.add(String.format(Locale.ROOT, "C%05d(%d)%s", i, i, i == size - 1 ? ";" : ","));
					lines.addAll(List.of("private final int v;", "Code(int v) {", "this.v = v;", "}", "}"));
					return FieldInitializersTest.parse(lines);
				},
				(size, root) -> {
					final var constants = FieldInitializersTest.membersOf(root).stream().filter(member ->
							member.getType() == TokenTypes.ENUM_CONSTANT_DEF
					).toList();
					final var start = WorkCounter.count();
					assertEquals(Collections.nCopies(size, Kind.RUNS_CODE), FieldInitializers.kindsOf(constants));
					assertEquals(Map.of(), FieldInitializers.constantReads(constants));
					assertEquals(Map.of(), FieldInitializers.bareForwardReads(constants));
					assertEquals(size + 1, FieldInitializers.bodyOrders(root).getFirst().names().size());
					return WorkCounter.count() - start;
				}
		);
	}

	@Scaling
	@Test
	public void testKeepsOrderScalesLinearly() throws Exception {
		assertScalesLinearly(
				5000,
				40_000,
				size -> {
					final var names = new ArrayList<String>(size);
					final var reads = new HashMap<String, Set<String>>();
					for (var i = 0; i < size; ++i) {
						names.add("m" + i);
						if (i > 0)
							reads.put("m" + i, Set.of("m" + (i - 1)));
					}
					final var statics = Collections.nCopies(size, false);
					final var literals = new BodyOrder(
							"T", names, statics, Collections.nCopies(size, Kind.LITERAL), Map.of(), Map.of()
					);
					final var reversed =
							new BodyOrder("T", names.reversed(), statics, literals.kinds(), Map.of(), Map.of());
					return List.of(
							literals,
							reversed,
							new BodyOrder("T", names, statics, Collections.nCopies(size, Kind.RUNS_CODE), reads, reads)
					);
				},
				(size, orders) -> {
					final var start = WorkCounter.count();
					assertTrue(FieldInitializers.keepsOrder(orders.getFirst(), orders.get(1)));
					assertTrue(FieldInitializers.keepsOrder(orders.getLast(), orders.getLast()));
					return WorkCounter.count() - start;
				}
		);
	}
}