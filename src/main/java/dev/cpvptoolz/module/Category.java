package dev.cpvptoolz.module;

public enum Category {
	COMBAT("Combat"),
	CRYSTAL("Crystal"),
	HUD("HUD");

	private final String title;

	Category(String title) {
		this.title = title;
	}

	public String title() {
		return title;
	}
}
