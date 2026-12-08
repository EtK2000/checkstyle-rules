package com.etk2000.checkstyle;

import org.w3c.dom.Element;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

/**
 * The nullness annotations IntelliJ is set to write for a project ({@code Settings > Editor >
 * Inspections > Nullable/NotNull problems}), by fully qualified name, as its {@code .idea/misc.xml}
 * keeps them: the {@code myDefaultNotNull} and {@code myDefaultNullable} options of the
 * {@code NullableNotNullManager} component.
 */
record IdeNullnessDefaults(@Nonnull String notNull, @Nonnull String nullable) {
	private static final String DOCTYPE_FEATURE = "http://apache.org/xml/features/disallow-doctype-decl";
	private static final String IDEA = ".idea";
	private static final String MANAGER = "NullableNotNullManager";
	private static final String MISC = "misc.xml";
	private static final String NOT_NULL_OPTION = "myDefaultNotNull";
	private static final String NULLABLE_OPTION = "myDefaultNullable";

	/**
	 * The defaults of the project {@code dir} belongs to: the one whose {@code .idea} directory is
	 * nearest above it. Null when there is none, or it sets neither default.
	 */
	@CheckReturnValue
	@Nullable
	static IdeNullnessDefaults find(@Nonnull Path dir) {
		for (var ancestor = dir.toAbsolutePath(); ancestor != null; ancestor = ancestor.getParent()) {
			final var idea = ancestor.resolve(IDEA);
			if (Files.isDirectory(idea))
				return read(idea.resolve(MISC));
		}
		return null;
	}

	/** The defaults {@code manager}'s options set, null when either is missing or blank. */
	@CheckReturnValue
	@Nullable
	private static IdeNullnessDefaults of(@Nonnull Element manager) {
		String notNull = null;
		String nullable = null;
		final var options = manager.getElementsByTagName("option");
		for (var i = 0; i < options.getLength(); ++i) {
			final var option = (Element) options.item(i);
			switch (option.getAttribute("name")) {
				case NOT_NULL_OPTION -> notNull = option.getAttribute("value");
				case NULLABLE_OPTION -> nullable = option.getAttribute("value");
				default -> {
				}
			}
		}
		return notNull == null || nullable == null || notNull.isBlank() || nullable.isBlank() ? null : new IdeNullnessDefaults(notNull, nullable);
	}

	/**
	 * The defaults {@code misc} sets, or null when it sets only one, or cannot be read: missing,
	 * malformed, or declaring a DOCTYPE, which IntelliJ never writes.
	 */
	@CheckReturnValue
	@Nullable
	static IdeNullnessDefaults read(@Nonnull Path misc) {
		if (!Files.isRegularFile(misc))
			return null;
		try {
			final var factory = DocumentBuilderFactory.newInstance();
			factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
			factory.setFeature(DOCTYPE_FEATURE, true);
			factory.setExpandEntityReferences(false);
			final var builder = factory.newDocumentBuilder();
			// its fatal errors throw, which the default handler also prints
			builder.setErrorHandler(new DefaultHandler());
			final var components = builder.parse(misc.toFile()).getElementsByTagName("component");
			for (var i = 0; i < components.getLength(); ++i) {
				final var component = (Element) components.item(i);
				if (MANAGER.equals(component.getAttribute("name")))
					return of(component);
			}
			return null;
		}
		catch (IOException | ParserConfigurationException | SAXException e) {
			return null;
		}
	}
}