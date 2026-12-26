package mod;

class InputModuleHolder {
	int damage(Counter counter) {
		final int damage = counter.modifier(1);
		final int narrow = counter.small();
		final int absolute = Math.abs(5L);
		final long wide = Math.abs(5L);
		final int thrown = Throwing.value();
		return damage + narrow + absolute + thrown + (int) wide;
	}
}