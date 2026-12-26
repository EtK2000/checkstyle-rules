package bulk;

import java.util.List;

class InputBulkHolder {
	void copy(List<String> source, ArrayList<String> target) {
		for (var item : source)
			target.add(item);
	}
}