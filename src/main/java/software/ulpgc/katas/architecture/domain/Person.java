package software.ulpgc.katas.architecture.domain;

import java.time.Instant;

public record Person(int id, String name, Instant birthday) {
}