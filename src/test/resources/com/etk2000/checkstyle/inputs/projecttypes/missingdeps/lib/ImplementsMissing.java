package lib;

import java.util.function.Supplier;

import missing.Dep;
import missing.Iface;

public class ImplementsMissing implements Iface, Supplier<Dep> {
	@Override
	public Dep get() {
		return null;
	}
}