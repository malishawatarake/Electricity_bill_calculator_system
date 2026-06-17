class Validation {
    public static int validateUnits(String input) {
        if (input == null || input.trim().isEmpty()) {
            throw new IllegalArgumentException("Units field cannot be empty");
        }
        try {
            int units = Integer.parseInt(input.trim());
            if (units < 0) throw new IllegalArgumentException("Units cannot be negative");
            return units;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Please enter a valid number for units");
        }
    }
}