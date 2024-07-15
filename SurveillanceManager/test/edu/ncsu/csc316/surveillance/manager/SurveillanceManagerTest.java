package edu.ncsu.csc316.surveillance.manager;

import static org.junit.Assert.*;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;

import org.junit.Before;
import org.junit.Test;

import edu.ncsu.csc316.dsa.list.ArrayBasedList;
import edu.ncsu.csc316.dsa.list.List;
import edu.ncsu.csc316.dsa.map.Map;
import edu.ncsu.csc316.surveillance.data.Call;
import edu.ncsu.csc316.surveillance.data.Person;
import edu.ncsu.csc316.surveillance.dsa.DataStructure;

/**
 * Tests the SurveillanceManager class.
 * Ensures that the methods in SurveillanceManager work correctly.
 */
public class SurveillanceManagerTest {

	/** The SurveillanceManager instance used for testing */
    private SurveillanceManager manager;

    /**
     * Sets up the test environment before each test.
     */
    @Before
    public void setUp() {
 
        List<Person> personList = new ArrayBasedList<>();
        personList.addLast(new Person("1234567890", "John", "Doe"));
        personList.addLast(new Person("0987654321", "Jane", "Smith"));
        personList.addLast(new Person("1122334455", "Jim", "Brown"));


        List<Call> callList = new ArrayBasedList<>();
        callList.addLast(new Call("1", new String[]{"1234567890", "0987654321"}, LocalDateTime.parse("2023-07-14T10:15:30"), 120));
        callList.addLast(new Call("2", new String[]{"0987654321", "1122334455"}, LocalDateTime.parse("2023-07-14T11:00:00"), 90));
        callList.addLast(new Call("3", new String[]{"1234567890", "1122334455"}, LocalDateTime.parse("2023-07-14T12:30:45"), 150)); 
        manager = new SurveillanceManager(personList, callList, DataStructure.UNORDEREDLINKEDMAP);
    }

    /**
     * Tests the getPeople method.
     */
    @Test
    public void testGetPeople() {
        Map<String, Person> people = manager.getPeople();
        assertNotNull(people);
        assertFalse(people.isEmpty());

  
        Person person = people.get("1234567890");
        assertNotNull(person);
        assertEquals("John", person.getFirst());
        assertEquals("Doe", person.getLast());
    }

    /**
     * Tests the getCallsByPerson method.
     */
    @Test
    public void testGetCallsByPerson() {
        Map<String, List<Call>> callsByPerson = manager.getCallsByPerson();
        assertNotNull(callsByPerson);
        assertFalse(callsByPerson.isEmpty());


        List<Call> calls = callsByPerson.get("1234567890");
        assertNotNull(calls);
        assertFalse(calls.isEmpty());


        Call call = calls.get(0);
        assertNotNull(call);
        assertEquals("1234567890", call.getPhoneNumbers()[0]);
        assertEquals(120, call.getDuration());
    }

    /**
     * Tests the getPeopleByHop method.
     */
    @Test
    public void testGetPeopleByHop() {
        Map<String, Integer> peopleByHop = manager.getPeopleByHop("1234567890");
        assertNotNull(peopleByHop);
        assertFalse(peopleByHop.isEmpty());


        assertEquals(Integer.valueOf(1), peopleByHop.get("0987654321"));

    }

    /**
     * Tests the multiple hop calculation in getPeopleByHop method.
     */
    @Test
    public void testMultipleHops() {
        Map<String, Integer> peopleByHop = manager.getPeopleByHop("1234567890");
        assertNotNull(peopleByHop);
        assertFalse(peopleByHop.isEmpty());


        assertEquals(Integer.valueOf(2), peopleByHop.get("1122334455"));

    }
 
    /**
     * Tests the constructor that accepts file inputs.
     * 
     * @throws IOException if an I/O error occurs
     */
	@Test
    public void testConstructorWithFileInputs() throws IOException {
        File peopleFile = File.createTempFile("people", ".txt");
        File callsFile = File.createTempFile("calls", ".txt");

        try (PrintWriter writer = new PrintWriter(new FileWriter(peopleFile))) {
            writer.println("1234567890,John,Doe");
            writer.println("0987654321,Jane,Smith");
            writer.println("1122334455,Jim,Brown");
        }


        try (PrintWriter writer = new PrintWriter(new FileWriter(callsFile))) {
            writer.println("1,Wed Nov 16 03:42:00 EST 2022,120,1234567890|0987654321");
            writer.println("2,Mon Aug 03 02:54:39 EDT 2020,90,0987654321|1122334455");
            writer.println("3,Fri Jul 14 12:30:45 EDT 2023,150,1234567890|1122334455");
        }

        SurveillanceManager manager = new SurveillanceManager(peopleFile.getAbsolutePath(), callsFile.getAbsolutePath());
        ReportManager reportManager = new ReportManager(peopleFile.getAbsolutePath(), callsFile.getAbsolutePath());
 
        assertEquals(2, manager.getPeople().size());
        assertEquals(3, manager.getCallsByPerson().size());

        peopleFile.delete();
        callsFile.delete();
    }
    
    /**
     * Tests that a FileNotFoundException is thrown when invalid files are used.
     * 
     * @throws FileNotFoundException expected exception
     */
    @Test(expected = FileNotFoundException.class)
    public void testFileNotFound() throws FileNotFoundException {
        new ReportManager("people.txt", "calls.txt", DataStructure.UNORDEREDLINKEDMAP ); 
    }
}