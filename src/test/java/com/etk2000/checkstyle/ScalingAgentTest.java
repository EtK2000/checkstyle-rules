package com.etk2000.checkstyle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.etk2000.checkstyle.work.WorkCounter;

import java.nio.file.Path;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

import org.junit.jupiter.api.Test;

/** What the agent of the {@code scalingTest} task does to a real test JVM. */
@Scaling
public class ScalingAgentTest {
	/** The work of reading a literal of {@code digits} digits: one step each, and one for the method. */
	@CheckReturnValue
	private static long literalWork(int digits) {
		final var literal = "1".repeat(digits);
		final var start = WorkCounter.count();
		assertNull(JavaNumericLiterals.integralValue(literal));
		return WorkCounter.count() - start;
	}

	/** What the JVMs {@link #testCountsMatchAcrossJvms} forks run. */
	public static void main(@Nonnull String[] args) {
		System.out.print(literalWork(500) + " " + literalWork(1000));
	}

	@Test
	public void testCountsMatchAcrossJvms() throws Exception {
		final var command = List.of(
				Path.of(System.getProperty("java.home"), "bin", "java").toString(),
				"-javaagent:" + System.getProperty("workAgentJar"),
				"-cp",
				System.getProperty("java.class.path"),
				ScalingAgentTest.class.getName()
		);
		for (var i = 0; i < 2; ++i) {
			final var process = new ProcessBuilder(command).redirectError(ProcessBuilder.Redirect.INHERIT).start();
			assertEquals("501 1001", new String(process.getInputStream().readAllBytes()));
			assertEquals(0, process.waitFor());
		}
	}

	@Test
	public void testProductionCodeIsCounted() {
		assertEquals(501, literalWork(500));
		assertEquals(1001, literalWork(1000));
	}

	@Test
	public void testTestCodeIsNotCounted() {
		final var start = WorkCounter.count();
		var sum = 0;
		for (var i = 0; i < 1000; ++i)
			sum += i;
		assertEquals(499_500, sum);
		assertEquals(0, WorkCounter.count() - start);
	}
}