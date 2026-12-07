package software.ulpgc.katas.architecture;

import java.time.LocalDate;

public record Person(int id, String name, LocalDate birthday) {
}