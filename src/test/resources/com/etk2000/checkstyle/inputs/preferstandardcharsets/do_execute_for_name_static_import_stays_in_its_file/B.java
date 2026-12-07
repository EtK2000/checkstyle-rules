import java.nio.charset.Charset;

class B extends Base {
	Charset f() {
		return forName("UTF-8");
	}
}