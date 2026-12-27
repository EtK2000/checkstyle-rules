package com.etk2000.checkstyle.inputs.preferimport;

import com.etk2000.jia.Import;

import java.awt.*;
import java.io.*;
import java.lang.annotation.*;
import java.security.KeyStore.*;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.*;
import java.util.function.Supplier;

class InputPreferImportBareUseExpressionSitesClean {
	Class<?> type = java.util.List.class;
	Object names = java.util.List.of();
}

class InputPreferImportBareUseFieldClean {
	List awtList;
	java.util.List<String> names;
}

class InputPreferImportBareUseLocalClean {
	com.foo.Button site;

	Object make() {
		final Button button = null;
		return button;
	}
}

class InputPreferImportBareUseParameterClean {
	com.foo.Canvas site;

	void draw(Canvas canvas) {}
}

class InputPreferImportBareUseReturnClean {
	com.foo.Checkbox site;

	Checkbox make() {
		return null;
	}
}

class InputPreferImportBareUseTypeArgumentClean {
	com.foo.Choice site;
	Map<String, Choice> byName;
}

class InputPreferImportBareUseWildcardBoundClean {
	Collection<? extends Color> colors;
	com.foo.Color site;
}

class InputPreferImportBareUseArrayClean {
	com.foo.Component site;
	Component[] components;
}

class InputPreferImportBareUseVarargsClean {
	com.foo.Container site;

	void add(Container... containers) {}
}

class InputPreferImportBareUseCastClean {
	com.foo.Cursor site;

	Object cast(Object source) {
		return (Cursor) source;
	}
}

class InputPreferImportBareUseInstanceofClean {
	com.foo.Dialog site;

	boolean isDialog(Object source) {
		return source instanceof Dialog dialog && dialog.isModal();
	}
}

class InputPreferImportBareUseSwitchPatternClean {
	com.foo.Dimension site;

	int width(Object source) {
		return switch (source) {
			case Dimension dimension -> dimension.width;
			default -> 0;
		};
	}
}

class InputPreferImportBareUseExtendsClean {
	abstract static class Wide extends Frame {}

	com.foo.Frame site;
}

class InputPreferImportBareUseImplementsClean {
	abstract static class Protected implements ProtectionParameter {}

	com.foo.ProtectionParameter site;
}

class InputPreferImportBareUseAnnotationClean {
	@Documented
	@interface Marked {}

	com.foo.Documented doc;
}

class InputPreferImportBareUseThrowsClean {
	com.foo.IOException failure;

	void read() throws IOException {}
}

class InputPreferImportBareUseCatchClean {
	com.foo.EOFException failure;

	void read(Runnable task) {
		try {
			task.run();
		}
		catch (EOFException e) {
			throw new IllegalStateException(e);
		}
	}
}

class InputPreferImportBareUseMultiCatchClean {
	com.foo.NotSerializableException failure;

	void read(Runnable task) {
		try {
			task.run();
		}
		catch (InterruptedIOException | NotSerializableException e) {
			throw new IllegalStateException(e);
		}
	}
}

class InputPreferImportBareUseNewClean {
	com.foo.Label site;
	Object made = new Label();
}

class InputPreferImportBareUseRecordComponentClean {
	record Padded(Insets insets) {}

	com.foo.Insets site;
}

class InputPreferImportBareUseClassLiteralClean {
	Class<?> type = Image.class;
	com.foo.Image site;
}

class InputPreferImportBareUseConstructorReferenceClean {
	com.foo.Panel site;
	Supplier<Object> make = Panel::new;
}

class InputPreferImportBareUseMethodReferenceClean {
	com.foo.Desktop site;
	Supplier<Object> desktop = Desktop::getDesktop;
}

class InputPreferImportBareUseCallHeadClean {
	com.foo.Executors site;
	Object executor = Executors.newSingleThreadExecutor();
}

class InputPreferImportBareUseFieldAccessHeadClean {
	Object desktop = SystemColor.desktop;
	com.foo.SystemColor site;
}

class InputPreferImportBareUseNestedQualifierHeadClean {
	Class<?> type = Entry.Attribute.class;
	java.util.Map.Entry<String, String> entry;
}

class InputPreferImportBareUseNoncanonicalClean {
	Entry bare;
	java.util.HashMap.Entry<String, String> entry;
}

class InputPreferImportBareUseTypeParameterBoundClean {
	com.foo.Point site;

	<T extends Point> void move(T point) {}
}

class InputPreferImportBareUseLambdaBodyClean {
	com.foo.Polygon site;
	Runnable task = () -> {
		final Polygon local = null;
		use(local);
	};
}

class InputPreferImportBareUseAnonymousBodyClean {
	com.foo.Rectangle site;
	Object holder = new Object() {
		Rectangle inner;
	};
}

class InputPreferImportBareUseEnumConstantBodyClean {
	enum Kind {
		A {
			Robot inner;
		}
	}

	com.foo.Robot site;
}

class InputPreferImportBareUseInitializerClean {
	com.foo.Scrollbar site;

	{
		final Scrollbar local = null;
		use(local);
	}
}

@Import(type = Shape.class, as = "S")
class InputPreferImportBareUseInsideIgnoredAnnotationClean {
	com.foo.Shape site;
}

class InputPreferImportBareUseBeforeSiteClean {
	Toolkit awt;
	com.foo.Toolkit site;
}

class InputPreferImportBareUseAfterSiteClean {
	com.foo.Window site;

	Window make() {
		return null;
	}
}

class InputPreferImportBareUseThreeSitesClean {
	TextArea awt;
	com.foo.TextArea first;

	com.foo.TextArea make(com.foo.TextArea second) {
		return second;
	}
}

class InputPreferImportBareUseBitwiseOrClean {
	int style = Font.BOLD | Font.ITALIC;
	com.foo.Font site;
}

class InputPreferImportBareUseSameMultiCatchClean {
	void bareFirst(Callable<?> task) throws Exception {
		try {
			task.call();
		}
		catch (UTFDataFormatException | com.foo.UTFDataFormatException e) {
			throw new IllegalStateException(e);
		}
	}

	void bareLast(Callable<?> task) throws Exception {
		try {
			task.call();
		}
		catch (com.foo.UTFDataFormatException | UTFDataFormatException e) {
			throw new IllegalStateException(e);
		}
	}
}