package software.ulpgc.katas.architecture.ports;

import software.ulpgc.katas.architecture.domain.Person;

import java.util.List;
import java.util.Optional;

public interface PersonDisplay {
    void showAll(List<Person> people);
    void showPerson(int searchedId, Optional<Person> person);
    void showError(String message);
}