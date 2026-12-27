package com.etk2000.checkstyle;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.Timeout.ThreadMode;

/**
 * Marks a test that calls {@link ScalingAssertions#assertScalesLinearly}: the {@code scalingTest} task
 * runs it, where the production classes count their work, and {@code test} leaves it out. The timeout
 * ends a run whose work is so far from linear that it would not finish.
 */
@Retention(RetentionPolicy.RUNTIME)
@Tag(Scaling.TAG)
@Target({ElementType.METHOD, ElementType.TYPE})
@Timeout(threadMode = ThreadMode.SEPARATE_THREAD, value = 120)
public @interface Scaling {
	String TAG = "scaling";
}