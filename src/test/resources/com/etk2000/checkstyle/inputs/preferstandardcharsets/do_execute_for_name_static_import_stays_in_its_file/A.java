import static java.nio.charset.Charset.forName;

import java.nio.charset.Charset;

class A {
	Charset f() {
		return forName("UTF-8");
	}
}