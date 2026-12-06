package com.etk2000.checkstyle.inputs.preferspecificapi.siblinghomonym;

class Properties {
	static class Text {
		Object get(int index) {
			return null;
		}

		int indexOf(String text) {
			return 0;
		}

		int length() {
			return 0;
		}
	}

	Text getProperty(String key) {
		return new Text();
	}
}