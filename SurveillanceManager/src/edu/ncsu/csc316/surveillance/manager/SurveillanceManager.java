package edu.ncsu.csc316.surveillance.manager;

import java.io.FileNotFoundException;

import edu.ncsu.csc316.dsa.list.List;
import edu.ncsu.csc316.dsa.map.Map;
import edu.ncsu.csc316.dsa.map.UnorderedLinkedMap;
import edu.ncsu.csc316.surveillance.data.Call;
import edu.ncsu.csc316.surveillance.data.Person;
import edu.ncsu.csc316.surveillance.dsa.Algorithm;
import edu.ncsu.csc316.surveillance.dsa.DSAFactory;
import edu.ncsu.csc316.surveillance.dsa.DataStructure;
import edu.ncsu.csc316.surveillance.io.InputReader;

/**
 * Manages surveillance data including people and their calls.
 * This class reads data from files or lists and organizes it into maps.
 * It also provides functionality to retrieve people and calls by hops.
 * 
 */
public class SurveillanceManager {

    /** Map to store people by their phone numbers */
    private Map<String, Person> people;
    
    /** Map to store calls by the phone numbers involved */
    private Map<String, List<Call>> callsByPerson;
  
    /**
     * Constructs a SurveillanceManager using the specified people and call files.
     * 
     * @param peopleFile the file containing people data
     * @param callFile the file containing call data
     * @throws FileNotFoundException if the file cannot be found
     */
    public SurveillanceManager(String peopleFile, String callFile) throws FileNotFoundException {
        this(peopleFile, callFile, DataStructure.UNORDEREDLINKEDMAP);
    }

    /**
     * Constructs a SurveillanceManager using the specified people and call files and a specified map type.
     * 
     * @param peopleFile the file containing people data
     * @param callFile the file containing call data
     * @param mapType the type of map to use
     * @throws FileNotFoundException if the file cannot be found
     */
    public SurveillanceManager(String peopleFile, String callFile, DataStructure mapType)
            throws FileNotFoundException {
        DSAFactory.setListType(DataStructure.SINGLYLINKEDLIST);
        DSAFactory.setComparisonSorterType(Algorithm.INSERTION_SORT);
        DSAFactory.setNonComparisonSorterType(Algorithm.COUNTING_SORT);
        DSAFactory.setMapType(mapType);
        
        people = DSAFactory.getMap(null);
        callsByPerson = DSAFactory.getMap(null);


        List<Person> personList = InputReader.readPersonData(peopleFile);
        List<Call> callList = InputReader.readCallData(callFile);


        for (Person person : personList) {
            people.put(person.getPhoneNumber(), person);
        }
        for (Call call : callList) {
            for (String phoneNumber : call.getPhoneNumbers()) {
                if (callsByPerson.get(phoneNumber) == null) {
                    callsByPerson.put(phoneNumber, DSAFactory.getIndexedList());
                }
                callsByPerson.get(phoneNumber).addLast(call);
            }
        }
    }

    /**
     * Constructs a SurveillanceManager using the specified lists of people and calls and a specified map type.
     * 
     * @param personList the list of people
     * @param callList the list of calls
     * @param mapType the type of map to use
     */

    public SurveillanceManager(List<Person> personList, List<Call> callList, DataStructure mapType) {
        DSAFactory.setListType(DataStructure.SINGLYLINKEDLIST);
        DSAFactory.setComparisonSorterType(Algorithm.INSERTION_SORT);
        DSAFactory.setNonComparisonSorterType(Algorithm.COUNTING_SORT);
        DSAFactory.setMapType(mapType);

        people = DSAFactory.getMap(null);
        callsByPerson = DSAFactory.getMap(null);


        for (Person person : personList) {
            people.put(person.getPhoneNumber(), person);
        }


        for (Call call : callList) {
            for (String phoneNumber : call.getPhoneNumbers()) {
                if (callsByPerson.get(phoneNumber) == null) {
                    callsByPerson.put(phoneNumber, DSAFactory.getIndexedList());
                }
                callsByPerson.get(phoneNumber).addLast(call);
            }
        }
    }
    
    /**
     * Returns the map of people.
     * 
     * @return the map of people
     */
    public Map<String, Person> getPeople() {
        return people;
    }

    /**
     * Returns the map of calls by person.
     * 
     * @return the map of calls by person
     */
    public Map<String, List<Call>> getCallsByPerson() {
        return callsByPerson;
    }

    /**
     * Returns the map of people by hops from a given origin phone number.
     * 
     * @param originPhoneNumber the origin phone number
     * @return the map of people by hops
     */
    public Map<String, Integer> getPeopleByHop(String originPhoneNumber) {
        Map<String, Integer> peopleByHop = new UnorderedLinkedMap<>();
        Map<String, Boolean> visited = new UnorderedLinkedMap<>();
        exploreCalls(originPhoneNumber, peopleByHop, 0, visited);
        return peopleByHop;
    }
    
    /**
     * Explores the calls recursively to determine the hops from the origin phone number.
     * 
     * @param phoneNumber the current phone number
     * @param peopleByHop the map of people by hops
     * @param hops the current number of hops
     * @param visited the map of visited phone numbers
     */
    private void exploreCalls(String phoneNumber, Map<String, Integer> peopleByHop, int hops, Map<String, Boolean> visited) {
        if (visited.get(phoneNumber) != null && visited.get(phoneNumber)) {
            return;
        }
        visited.put(phoneNumber, true);
        if (peopleByHop.get(phoneNumber) == null || peopleByHop.get(phoneNumber) > hops) {
            peopleByHop.put(phoneNumber, hops);
        }
        if (callsByPerson.get(phoneNumber) != null) {
            for (Call call : callsByPerson.get(phoneNumber)) {
                for (String number : call.getPhoneNumbers()) {
                    if (!number.equals(phoneNumber)) {
                        exploreCalls(number, peopleByHop, hops + 1, visited);
                    }
                }
            }
        }
    }
}