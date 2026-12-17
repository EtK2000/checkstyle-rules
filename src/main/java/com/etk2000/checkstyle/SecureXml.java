package com.etk2000.checkstyle;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

/** Parsers for XML a project hands the plugin, which never fetch anything the document names. */
public final class SecureXml {
	private static final String DOCTYPE_FEATURE = "http://apache.org/xml/features/disallow-doctype-decl";
	private static final String EXTERNAL_DTD_FEATURE = "http://apache.org/xml/features/nonvalidating/load-external-dtd";
	private static final String GENERAL_ENTITIES_FEATURE = "http://xml.org/sax/features/external-general-entities";
	private static final String PARAMETER_ENTITIES_FEATURE = "http://xml.org/sax/features/external-parameter-entities";

	/**
	 * A factory with secure processing on and entity references left unexpanded. With
	 * {@code allowDoctype} a DOCTYPE parses, but neither its DTD nor any external entity is loaded,
	 * and XInclude is off; without it, a DOCTYPE fails the parse.
	 */
	@CheckReturnValue
	@Nonnull
	public static DocumentBuilderFactory factory(boolean allowDoctype) throws ParserConfigurationException {
		final var factory = DocumentBuilderFactory.newInstance();
		factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
		if (allowDoctype) {
			factory.setFeature(EXTERNAL_DTD_FEATURE, false);
			factory.setFeature(GENERAL_ENTITIES_FEATURE, false);
			factory.setFeature(PARAMETER_ENTITIES_FEATURE, false);
			factory.setXIncludeAware(false);
		}
		else
			factory.setFeature(DOCTYPE_FEATURE, true);
		factory.setExpandEntityReferences(false);
		return factory;
	}

	private SecureXml() {
	}
}