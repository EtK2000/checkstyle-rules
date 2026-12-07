class T {
	byte[] encode(String s) throws Exception {
		return s.getBytes("UTF-8");
	}

	String name() {
		return StandardCharsets.UTF_8;
	}
}