package library;

import java.util.Objects;

public class Member {
    private final String number;
    private final String name;

    public Member(String number, String name) {
        this.number = Objects.requireNonNull(number);
        this.name = Objects.requireNonNull(name);
    }

    public String getNumber() { return number; }
    public String getName() { return name; }
}
