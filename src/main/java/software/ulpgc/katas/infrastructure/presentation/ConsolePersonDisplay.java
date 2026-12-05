package software.ulpgc.katas.infrastructure.presentation;

import software.ulpgc.katas.architecture.domain.Person;
import software.ulpgc.katas.architecture.ports.PersonDisplay;

import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class ConsolePersonDisplay implements PersonDisplay {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE.withZone(ZoneOffset.UTC);

    @Override
    public void showAll(List<Person> people) {
        System.out.println("Total de personas registradas: " + people.size());
        for (Person person : people) {
            System.out.printf(" - [%d] %s (Nacimiento: %s)%n",
                    person.id(),
                    person.name(),
                    DATE_FORMATTER.format(person.birthday()));
        }
    }

    @Override
    public void showPerson(int searchedId, Optional<Person> person) {
        person.ifPresentOrElse(
                p -> System.out.printf("Búsqueda ID=%d -> Encontrado: %s (%s)%n",
                        searchedId, p.name(), DATE_FORMATTER.format(p.birthday())),
                () -> System.out.printf("Búsqueda ID=%d -> No existe ningún registro con ese ID.%n", searchedId)
        );
    }

    @Override
    public void showError(String message) {
        System.out.println("[ERROR DE PERSISTENCIA] " + message);
    }
}