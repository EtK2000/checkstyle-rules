package com.etk2000.checkstyle.gradle.fix;

import com.etk2000.checkstyle.BaseCheckTest;
import com.puppycrawl.tools.checkstyle.api.AbstractCheck;
import com.puppycrawl.tools.checkstyle.api.AuditEvent;

import java.io.File;
import java.util.List;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;

public record TreeWalkerCheck(@Nonnull Class<? extends AbstractCheck> checkClass) implements CheckModule {
	@CheckReturnValue
	@Nonnull
	@Override
	public String name() {
		return checkClass.getSimpleName();
	}

	@Nonnull
	@Override
	public List<AuditEvent> run(@Nonnull File file, @Nonnull String... properties) throws Exception {
		return BaseCheckTest.runCheckOnDiskFile(checkClass, file, properties);
	}

	@CheckReturnValue
	@Nonnull
	@Override
	public String topic() {
		return BaseCheckTest.deriveTopic(checkClass);
	}
}