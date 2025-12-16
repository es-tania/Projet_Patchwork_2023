package fr.uge.patchwork;


public enum SpecialCell implements NestedCell {
    LEATHER,
    BUTTONS;

    @Override
    public String toString() {
        switch (this) {
            case LEATHER:
                return "#";
            case BUTTONS:
                return "O";
            default:
                return null;
        }
    }
}