package bulk;

import java.util.Collection;
import java.util.HashSet;

public class ArrayList<E> extends HashSet<E> {
	@Override
	public boolean addAll(Collection<? extends E> items) {
		return super.addAll(items);
	}
}