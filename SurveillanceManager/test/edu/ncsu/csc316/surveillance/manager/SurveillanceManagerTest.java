package edu.ncsu.csc316.surveillance.manager;

import static org.junit.Assert.*;

import java.io.FileNotFoundException;
import java.time.LocalDateTime;
import java.util.ArrayList;

import org.junit.Before;
import org.junit.Test;

import edu.ncsu.csc316.dsa.list.ArrayBasedList;
import edu.ncsu.csc316.dsa.list.List;
import edu.ncsu.csc316.dsa.map.Map;
import edu.ncsu.csc316.surveillance.data.Call;
import edu.ncsu.csc316.surveillance.data.Person;
import edu.ncsu.csc316.surveillance.dsa.DataStructure;

public class SurveillanceManagerTest {

    private SurveillanceManager manager;

    @Before
    public void setUp() {
        // Create test data for people
        List<Person> personList = new ArrayBasedList<>();
        personList.addLast(new Person("1234567890", "John", "Doe"));
        personList.addLast(new Person("0987654321", "Jane", "Smith"));
        personList.addLast(new Person("1122334455", "Jim", "Brown"));

        // Create test data for calls
        List<Call> callList = new ArrayBasedList<>();
        callList.addLast(new Call("1", new String[]{"1234567890", "0987654321"}, LocalDateTime.parse("2023-07-14T10:15:30"), 120));
        callList.addLast(new Call("2", new String[]{"0987654321", "1122334455"}, LocalDateTime.parse("2023-07-14T11:00:00"), 90));
        callList.addLast(new Call("3", new String[]{"1234567890", "1122334455"}, LocalDateTime.parse("2023-07-14T12:30:45"), 150));


        // Initialize the SurveillanceManager with the test data
        manager = new SurveillanceManager(personList, callList, DataStructure.UNORDEREDLINKEDMAP);
    }

    @Test
    public void testGetPeople() {
        Map<String, Person> people = manager.getPeople();
        assertNotNull(people);
        assertFalse(people.isEmpty());

        // Check that a known person is in the map
        Person person = people.get("1234567890");
        assertNotNull(person);
        assertEquals("John", person.getFirst());
        assertEquals("Doe", person.getLast());
    }

    @Test
    public void testGetCallsByPerson() {
        Map<String, List<Call>> callsByPerson = manager.getCallsByPerson();
        assertNotNull(callsByPerson);
        assertFalse(callsByPerson.isEmpty());

        // Check that calls exist for a known phone number
        List<Call> calls = callsByPerson.get("1234567890");
        assertNotNull(calls);
        assertFalse(calls.isEmpty());

        // Validate the details of a known call
        Call call = calls.get(0);
        assertNotNull(call);
        assertEquals("1234567890", call.getPhoneNumbers()[0]);
        assertEquals(120, call.getDuration());
    }

    @Test
    public void testGetPeopleByHop() {
        Map<String, Integer> peopleByHop = manager.getPeopleByHop("1234567890");
        assertNotNull(peopleByHop);
        assertFalse(peopleByHop.isEmpty());


        assertEquals(Integer.valueOf(1), peopleByHop.get("0987654321"));

        // Add more assertions based on the expected hop results in the test data
    }

    @Test
    public void testMultipleHops() {
        Map<String, Integer> peopleByHop = manager.getPeopleByHop("1234567890");
        assertNotNull(peopleByHop);
        assertFalse(peopleByHop.isEmpty());


        assertEquals(Integer.valueOf(2), peopleByHop.get("1122334455"));

        // Add more assertions based on the expected hop results in the test data
    }

    @Test(expected = FileNotFoundException.class)
    public void testFileNotFound() throws FileNotFoundException {
        // Test for a scenario where files are not found
        new SurveillanceManager("invalid_people_file.txt", "invalid_calls_file.txt");
    }
}
