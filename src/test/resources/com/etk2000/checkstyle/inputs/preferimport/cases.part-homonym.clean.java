package com.etk2000.checkstyle.inputs.preferimport;

import java.time.Instant;
import java.util.ArrayList;
import java.util.function.Function;
import java.util.function.Supplier;

class InputPreferImportHomonymAcrossTopLevelAClean {
	com.a.Thing thing;
}

class InputPreferImportHomonymAcrossTopLevelBClean {
	com.b.Thing thing;
}

@Delay(unit = java.util.concurrent.TimeUnit.SECONDS)
class InputPreferImportHomonymAnnotationArgEnumClean {
	com.foo.TimeUnit other;
}

@com.a.Marker
class InputPreferImportHomonymAnnotationNamesClean {
	@com.b.Marker
	Object marked;
}

class InputPreferImportHomonymCallCallClean {
	Object parse(String text) {
		return java.sql.Date.valueOf(text);
	}

	Object wrap(Instant instant) {
		return java.util.Date.from(instant);
	}
}

class InputPreferImportHomonymCallTypeClean {
	java.net.Proxy proxy;

	boolean isProxy(Class<?> type) {
		return java.lang.reflect.Proxy.isProxyClass(type);
	}
}

class InputPreferImportHomonymFieldMethodRefClean {
	Function<String, ?> parser = java.util.concurrent.Future.State::valueOf;
	Object state = java.lang.Thread.State.NEW;
}

class InputPreferImportHomonymHeaderBodyClean extends com.a.Base {
	com.b.Base other;
}

class InputPreferImportHomonymLambdaAnonymousClean {
	Object anonymous = new Object() {
		java.util.Timer timer;
	};
	Supplier<?> timer = () -> new javax.swing.Timer(1, null);
}

class InputPreferImportHomonymLiteralNewClean {
	Class<?> type = java.lang.annotation.Annotation.class;
	Object annotation = new java.text.Annotation("x");
}

class InputPreferImportHomonymMultiCatchClean {
	com.b.Failure failure;

	void run() {
		try {
			call();
		}
		catch (com.a.Failure | IllegalStateException e) {
			handle(e);
		}
	}
}

class InputPreferImportHomonymMultiDeclaratorClean {
	com.a.Part first, second;
	com.b.Part third;
}

class InputPreferImportHomonymNestedFqnsClean {
	java.security.KeyStore.Entry keyEntry;
	java.util.Map.Entry<String, String> mapEntry;
}

class InputPreferImportHomonymNoncanonicalClean {
	java.security.KeyStore.Entry store;
	java.util.HashMap.Entry<String, String> entry;
}

class InputPreferImportHomonymOddFirstClean {
	void use(com.b.Gizmo first, com.a.Gizmo second, com.a.Gizmo third) {}
}

class InputPreferImportHomonymOddLastClean {
	void use(com.a.Gadget first, com.a.Gadget second, com.b.Gadget third) {}
}

class InputPreferImportHomonymOddMiddleClean {
	void use(com.a.Doohickey first, com.b.Doohickey second, com.a.Doohickey third) {}
}

class InputPreferImportHomonymOffClasspathTypeArgClean {
	Object list = new ArrayList<com.a.Unknown>();
	com.b.Unknown other;
}

class InputPreferImportHomonymPackageCaseClean {
	void use(com.a.Token lower, com.A.Token upper) {}
}

class InputPreferImportHomonymParameterisedPrefixClean {
	com.a.Outer<String>.Inner inner;
	com.b.Outer other;
}

class InputPreferImportHomonymTypeAnnotatedClean {
	void use(com.a.@Ann Holder annotated, com.b.Holder plain) {}
}

class InputPreferImportHomonymTypeTypeClean {
	void use(com.a.Widget first, com.b.Widget second, com.a.Widget[] all) {}
}