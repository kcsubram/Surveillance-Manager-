package edu.ncsu.csc316.surveillance.manager;

import static org.junit.Assert.*;


import java.io.FileNotFoundException;
import java.time.LocalDateTime;

import org.junit.Before;
import org.junit.Test;

import edu.ncsu.csc316.dsa.list.ArrayBasedList;
import edu.ncsu.csc316.dsa.list.List;
import edu.ncsu.csc316.surveillance.data.Call;
import edu.ncsu.csc316.surveillance.data.Person;
import edu.ncsu.csc316.surveillance.dsa.DataStructure;

/**
 * Tests the ReportManager class.
 * This class ensures the functionality of the ReportManager methods
 * such as getting calls by person and getting people covered by a warrant.
 * It includes test cases to validate the expected behavior of the methods.
 * 
 */
public class ReportManagerTest {

	/** The ReportManager instance used for testing */
    private ReportManager reportManager;

    /**
     * Sets up the test environment before each test case.
     * This includes initializing the ReportManager with test data.
     * 
     * @throws FileNotFoundException if the file cannot be found
     */
    @Before
    public void setUp() throws FileNotFoundException {

        List<Person> personList = new ArrayBasedList<>();
        personList.addLast(new Person("1234567890", "John", "Doe"));
        personList.addLast(new Person("0987654321", "Jane", "Smith"));
        personList.addLast(new Person("1122334455", "Jim", "Brown"));

        List<Call> callList = new ArrayBasedList<>();
        callList.addLast(new Call("1", new String[]{"1234567890", "0987654321"}, LocalDateTime.parse("2023-07-14T10:15:30"), 120));
        callList.addLast(new Call("2", new String[]{"0987654321", "1122334455"}, LocalDateTime.parse("2023-07-14T11:00:00"), 90));
        callList.addLast(new Call("3", new String[]{"1234567890", "1122334455"}, LocalDateTime.parse("2023-07-14T12:30:45"), 150));

        SurveillanceManager surveillanceManager = new SurveillanceManager(personList, callList, DataStructure.UNORDEREDLINKEDMAP);
        reportManager = new ReportManager(surveillanceManager);
    }

    /**
     * Tests the getCallsByPerson method of ReportManager.
     * Ensures that the method correctly generates a report of calls by person.
     */
    @Test
    public void testGetCallsByPerson() {
        String result = reportManager.getCallsByPerson();
        assertNotNull(result);
        assertTrue(result.contains("Calls involving 1234567890 (John Doe):"));
        assertTrue(result.contains("Calls involving 0987654321 (Jane Smith):"));
        assertTrue(result.contains("Calls involving 1122334455 (Jim Brown):"));
    }

    /**
     * Tests the getPeopleCoveredByWarrant method of ReportManager.
     * Ensures that the method correctly generates a report of people covered by a warrant
     * originating from a specific phone number and within a certain number of hops.
     */
    @Test
    public void testGetPeopleCoveredByWarrant() {
        String result = reportManager.getPeopleCoveredByWarrant(1, "1234567890");
        assertNotNull(result);
        assertTrue(result.contains("Phone numbers covered by a 1-hop warrant originating from 1234567890 (John Doe):"));
        assertTrue(result.contains("1-hop: 0987654321 (Jane Smith)"));
        assertFalse(result.contains("2-hop: 1122334455 (Jim Brown)"));

        result = reportManager.getPeopleCoveredByWarrant(2, "1234567890");
        assertTrue(result.contains("2-hop: 1122334455 (Jim Brown)"));
    }

    /**
     * Tests the ReportManager constructor that takes file paths.
     * Ensures that a FileNotFoundException is thrown when the files cannot be found.
     * 
     * @throws FileNotFoundException if the file cannot be found
     */
    @Test(expected = FileNotFoundException.class)
    public void testFileNotFound() throws FileNotFoundException {
        new ReportManager("calls.txt", "people.txt", DataStructure.UNORDEREDLINKEDMAP );
    }
}