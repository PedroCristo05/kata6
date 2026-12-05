package software.ulpgc.katas.architecture.ports;

import software.ulpgc.katas.architecture.domain.Person;

import java.io.Closeable;
import java.util.List;
import java.util.Optional;

public interface PersonStore extends Closeable {
    List<Person> loadAll();
    Optional<Person> load(int id);
    void store(Person person);
    void store(List<Person> people);
}