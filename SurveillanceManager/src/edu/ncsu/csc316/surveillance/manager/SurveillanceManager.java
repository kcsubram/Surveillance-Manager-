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

public class SurveillanceManager {

    // Add private fields, as necessary
    private Map<String, Person> people;
    private Map<String, List<Call>> callsByPerson;
    
    public SurveillanceManager(String peopleFile, String callFile) throws FileNotFoundException {
        this(peopleFile, callFile, DataStructure.UNORDEREDLINKEDMAP);
    }

    public SurveillanceManager(String peopleFile, String callFile, DataStructure mapType)
            throws FileNotFoundException {
        DSAFactory.setListType(DataStructure.SINGLYLINKEDLIST);
        DSAFactory.setComparisonSorterType(Algorithm.INSERTION_SORT);
        DSAFactory.setNonComparisonSorterType(Algorithm.COUNTING_SORT);
        DSAFactory.setMapType(mapType);
        
        people = DSAFactory.getMap(null);
        callsByPerson = DSAFactory.getMap(null);

        // Read the data from the files
        List<Person> personList = InputReader.readPersonData(peopleFile);
        List<Call> callList = InputReader.readCallData(callFile);

        // Populate the people map
        for (Person person : personList) {
            people.put(person.getPhoneNumber(), person);
        }

        // Populate the callsByPerson map
        for (Call call : callList) {
            for (String phoneNumber : call.getPhoneNumbers()) {
                if (callsByPerson.get(phoneNumber) == null) {
                    callsByPerson.put(phoneNumber, DSAFactory.getIndexedList());
                }
                callsByPerson.get(phoneNumber).addLast(call);
            }
        }
    }

    public SurveillanceManager(List<Person> personList, List<Call> callList, DataStructure mapType) {
        DSAFactory.setListType(DataStructure.SINGLYLINKEDLIST);
        DSAFactory.setComparisonSorterType(Algorithm.INSERTION_SORT);
        DSAFactory.setNonComparisonSorterType(Algorithm.COUNTING_SORT);
        DSAFactory.setMapType(mapType);

        people = DSAFactory.getMap(null);
        callsByPerson = DSAFactory.getMap(null);

        // Populate the people map
        for (Person person : personList) {
            people.put(person.getPhoneNumber(), person);
        }

        // Populate the callsByPerson map
        for (Call call : callList) {
            for (String phoneNumber : call.getPhoneNumbers()) {
                if (callsByPerson.get(phoneNumber) == null) {
                    callsByPerson.put(phoneNumber, DSAFactory.getIndexedList());
                }
                callsByPerson.get(phoneNumber).addLast(call);
            }
        }
    }
    
    public Map<String, Person> getPeople() {
        return people;
    }

    public Map<String, List<Call>> getCallsByPerson() {
        return callsByPerson;
    }

    public Map<String, Integer> getPeopleByHop(String originPhoneNumber) {
        Map<String, Integer> peopleByHop = new UnorderedLinkedMap<>();
        Map<String, Boolean> visited = new UnorderedLinkedMap<>();
        exploreCalls(originPhoneNumber, peopleByHop, 0, visited);
        return peopleByHop;
    }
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
