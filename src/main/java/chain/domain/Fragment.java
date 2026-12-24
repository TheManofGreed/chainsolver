package chain.domain;

public record Fragment(int index, String digits) {
    public Fragment {
        if (index < 0) throw new IllegalArgumentException("index must be >= 0");
        if (digits == null || digits.isEmpty())
            throw new IllegalArgumentException("digits must be non-empty");
        for (int i = 0; i < digits.length(); i++) {
            if (!Character.isDigit(digits.charAt(i)))
                throw new IllegalArgumentException("Fragment must contain only digits: " + digits);
        }
    }
    public int length() { return digits.length(); }
}