package edu.ncsu.csc316.surveillance.manager;

import static org.junit.Assert.*;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.Arrays;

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
    
    @SuppressWarnings("unchecked")
	@Test
    public void testConstructorWithFileInputs() throws IOException {
        // Create temporary files for people and calls data
        File peopleFile = File.createTempFile("people", ".txt");
        File callsFile = File.createTempFile("calls", ".txt");

        // Write test data to the people file
        try (PrintWriter writer = new PrintWriter(new FileWriter(peopleFile))) {
            writer.println("1234567890,John,Doe");
            writer.println("0987654321,Jane,Smith");
            writer.println("1122334455,Jim,Brown");
        }

        // Write test data to the calls file
        try (PrintWriter writer = new PrintWriter(new FileWriter(callsFile))) {
            writer.println("1,Wed Nov 16 03:42:00 EST 2022,120,1234567890|0987654321");
            writer.println("2,Mon Aug 03 02:54:39 EDT 2020,90,0987654321|1122334455");
            writer.println("3,Fri Jul 14 12:30:45 EDT 2023,150,1234567890|1122334455");
        }

        // Instantiate the SurveillanceManager with the created files
        SurveillanceManager manager = new SurveillanceManager(peopleFile.getAbsolutePath(), callsFile.getAbsolutePath());
        ReportManager reportManager = new ReportManager(peopleFile.getAbsolutePath(), callsFile.getAbsolutePath());
        // Perform assertions to verify the correctness of the constructor
        assertNotNull(manager);
        assertEquals(2, manager.getPeople().size());
        assertEquals(3, manager.getCallsByPerson().size());

        // Clean up temporary files
        peopleFile.delete();
        callsFile.delete();
    }
    @Test(expected = FileNotFoundException.class)
    public void testFileNotFound() throws FileNotFoundException {
        new ReportManager("people.txt", "calls.txt",DataStructure.UNORDEREDLINKEDMAP );
    }
}