package lib;

import java.util.List;

import missing.Base;
import missing.Dep;
import missing.Problem;

public class UsesMissing {
	public static class Inner extends Base {
	}

	public interface Sam {
		Dep apply(Dep dep);
	}

	public static final int CONSTANT = 1;

	public static Dep staticField;

	public static Dep sget(int x) {
		return null;
	}

	public Dep field;
	public List<Dep> generic;

	public UsesMissing() {
	}

	public UsesMissing(Dep dep) {
	}

	public Dep get() {
		return null;
	}

	public List<Dep> list() {
		return null;
	}

	public void take(Dep dep) {
	}

	public void take(String text) {
	}

	public void thrower() throws Problem {
	}

	public void varargs(Dep... deps) {
	}
}