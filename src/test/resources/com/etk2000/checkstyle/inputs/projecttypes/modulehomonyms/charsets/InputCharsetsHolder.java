package charsets;

class InputCharsetsHolder {
	byte[] bytes(String text) {
		return text.getBytes("UTF-8");
	}
}