package fr.uge.patchwork;

import java.util.Objects;

public record CellFabric(String shape, String color) {
	public CellFabric {
		Objects.requireNonNull(shape);
		Objects.requireNonNull(color);
		if(shape.isBlank() || color.isBlank()) {
			throw new IllegalArgumentException("Argument shape and/or color is null");
		}
	}
	
	public CellFabric(String shape) {
		this(shape,shape);
	}
}
