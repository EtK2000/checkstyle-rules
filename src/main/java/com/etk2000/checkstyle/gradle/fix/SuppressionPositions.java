package com.etk2000.checkstyle.gradle.fix;

import com.etk2000.checkstyle.SecureXml;
import com.puppycrawl.tools.checkstyle.api.CheckstyleException;
import com.puppycrawl.tools.checkstyle.api.Configuration;

import org.w3c.dom.Element;
import org.xml.sax.SAXException;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.xml.parsers.ParserConfigurationException;

/**
 * The files the {@code suppress} elements of a run's {@code suppressions.xml} pin lines or columns
 * in. A fix that adds, removes or moves a line of such a file leaves the element covering other code,
 * whichever check it names, since the user's own {@code checkstyle} run reads the same file.
 *
 * @param files one {@code files} pattern per pinning element; an element without one matches every
 *              file, as the empty pattern does
 */
record SuppressionPositions(@Nonnull List<Pattern> files) {
	private static final String FILES = "files";

	/** The root of {@code file}, read without fetching the DTD or any external entity it names. */
	@CheckReturnValue
	@Nonnull
	private static Element parse(@Nonnull File file) throws CheckstyleException {
		try {
			return SecureXml.factory(true).newDocumentBuilder().parse(file).getDocumentElement();
		}
		catch (IOException | ParserConfigurationException | SAXException e) {
			throw new CheckstyleException("Cannot read " + file, e);
		}
	}

	/** The pinning elements of the {@code SuppressionFilter}s {@code checkerConfig} hangs on the Checker. */
	@CheckReturnValue
	@Nonnull
	static SuppressionPositions read(@Nonnull Configuration checkerConfig) throws CheckstyleException {
		final var files = new ArrayList<Pattern>();
		for (var child : checkerConfig.getChildren()) {
			if (!"SuppressionFilter".equals(child.getName()))
				continue;
			final var file = new File(child.getProperty("file"));
			if (!file.isFile())
				continue;
			final var suppresses = parse(file).getElementsByTagName("suppress");
			for (var i = 0; i < suppresses.getLength(); ++i) {
				final var suppress = (Element) suppresses.item(i);
				if (suppress.hasAttribute("lines") || suppress.hasAttribute("columns"))
					files.add(Pattern.compile(suppress.getAttribute(FILES)));
			}
		}
		return new SuppressionPositions(List.copyOf(files));
	}

	/** Whether an element pins lines or columns in the file at {@code fileName}, matched as Checkstyle matches it. */
	@CheckReturnValue
	boolean pinsPositionsIn(@Nonnull String fileName) {
		for (var pattern : files) {
			if (pattern.matcher(fileName).find())
				return true;
		}
		return false;
	}
}