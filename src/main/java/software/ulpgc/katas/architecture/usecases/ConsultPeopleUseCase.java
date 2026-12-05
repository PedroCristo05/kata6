package software.ulpgc.katas.architecture.usecases;

import software.ulpgc.katas.architecture.domain.Person;
import software.ulpgc.katas.architecture.domain.StoreException;
import software.ulpgc.katas.architecture.ports.PersonDisplay;
import software.ulpgc.katas.architecture.ports.PersonStore;

import java.util.List;
import java.util.Optional;

public class ConsultPeopleUseCase {
    private final PersonStore store;
    private final PersonDisplay display;

    public ConsultPeopleUseCase(PersonStore store, PersonDisplay display) {
        this.store = store;
        this.display = display;
    }

    public void execute(int personIdToFind) {
        try {
            List<Person> allPeople = store.loadAll();
            display.showAll(allPeople);

            Optional<Person> found = store.load(personIdToFind);
            display.showPerson(personIdToFind, found);
        } catch (StoreException e) {
            display.showError(e.getMessage());
        }
    }
}