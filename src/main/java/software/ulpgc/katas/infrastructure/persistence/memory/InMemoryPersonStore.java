package software.ulpgc.katas.infrastructure.persistence.memory;

import software.ulpgc.katas.architecture.domain.Person;
import software.ulpgc.katas.architecture.ports.PersonStore;

import java.util.*;

public class InMemoryPersonStore implements PersonStore {
    private final Map<Integer, Person> storage = new LinkedHashMap<>();

    public InMemoryPersonStore(List<Person> initialPeople) {
        store(initialPeople);
    }

    @Override
    public List<Person> loadAll() {
        return List.copyOf(storage.values());
    }

    @Override
    public Optional<Person> load(int id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public void store(Person person) {
        storage.put(person.id(), person);
    }

    @Override
    public void store(List<Person> people) {
        people.forEach(this::store);
    }

    @Override
    public void close() {
        storage.clear();
    }
}