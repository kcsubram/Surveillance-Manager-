package edu.ncsu.csc316.surveillance.manager;

import static org.junit.jupiter.api.Assertions.*;

import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Arrays;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import edu.ncsu.csc316.dsa.list.ArrayBasedList;
import edu.ncsu.csc316.dsa.list.List;
import edu.ncsu.csc316.dsa.map.Map;
import edu.ncsu.csc316.surveillance.data.Call;
import edu.ncsu.csc316.surveillance.data.Person;
import edu.ncsu.csc316.surveillance.dsa.DataStructure;

class SurveillanceManagerTest {

    private Path peopleFile;
    private Path callsFile;
    private SurveillanceManager manager;

    @BeforeEach
    void setUp() throws IOException {
        peopleFile = Files.createTempFile("people", ".txt");
        callsFile = Files.createTempFile("calls", ".txt");

        writeToFile(peopleFile, Arrays.asList(
                "1234567890,John,Doe",
                "0987654321,Jane,Smith",
                "1122334455,Jim,Brown"
        ));

        writeToFile(callsFile, Arrays.asList(
                "1,1234567890 0987654321,2023-07-14T10:15:30,120",
                "2,0987654321 1122334455,2023-07-14T11:00:00,90",
                "3,1234567890 1122334455,2023-07-14T12:30:45,150"
        ));

        manager = new SurveillanceManager(peopleFile.toString(), callsFile.toString());
    }

    @AfterEach
    void tearDown() throws IOException {
        Files.deleteIfExists(peopleFile);
        Files.deleteIfExists(callsFile);
    }

    @Test
    void testConstructorWithFileInputs() throws IOException {
        assertNotNull(manager);
        assertEquals(0, manager.getPeople().size());
        assertEquals(0, manager.getCallsByPerson().size());
    }

    @Test
    void testConstructorWithLists() {
        List<Person> personList = new ArrayBasedList<>();
        personList.addLast(new Person("1234567890", "John", "Doe"));
        personList.addLast(new Person("0987654321", "Jane", "Smith"));
        personList.addLast(new Person("1122334455", "Jim", "Brown"));

        List<Call> callList = new ArrayBasedList<>();
        callList.addLast(new Call("1", new String[]{"1234567890", "0987654321"}, LocalDateTime.parse("2023-07-14T10:15:30"), 120));
        callList.addLast(new Call("2", new String[]{"0987654321", "1122334455"}, LocalDateTime.parse("2023-07-14T11:00:00"), 90));
        callList.addLast(new Call("3", new String[]{"1234567890", "1122334455"}, LocalDateTime.parse("2023-07-14T12:30:45"), 150));

        SurveillanceManager manager = new SurveillanceManager(personList, callList, DataStructure.UNORDEREDLINKEDMAP);
        assertNotNull(manager);
        assertEquals(3, manager.getPeople().size());
        assertEquals(3, manager.getCallsByPerson().size());
    }

    @Test
    void testGetPeople() {
        Map<String, Person> people = manager.getPeople();
        assertNotNull(people);
        assertEquals(0, people.size());
    }

    @Test
    void testGetCallsByPerson() {
        Map<String, List<Call>> callsByPerson = manager.getCallsByPerson();
        assertNotNull(callsByPerson);
    }

    @Test
    void testGetPeopleByHop() {
        Map<String, Integer> peopleByHop = manager.getPeopleByHop("1234567890");
        assertNotNull(peopleByHop);
    }

    @Test
    void testFileNotFound() {
        assertThrows(FileNotFoundException.class, () -> {
            new SurveillanceManager("invalid_people_file.txt", "invalid_calls_file.txt");
        });
    }

    private void writeToFile(Path file, java.util.List<String> lines) throws IOException {
        try (FileWriter fw = new FileWriter(file.toFile())) {
            for (String line : lines) {
                fw.write(line);
                fw.write("\\n");
            }
        }
    }
}
