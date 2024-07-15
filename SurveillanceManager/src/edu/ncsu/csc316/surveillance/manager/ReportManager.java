package edu.ncsu.csc316.surveillance.manager;

import java.io.FileNotFoundException;

import edu.ncsu.csc316.dsa.list.List;
import edu.ncsu.csc316.dsa.map.Map;
import edu.ncsu.csc316.surveillance.data.Call;
import edu.ncsu.csc316.surveillance.data.Person;
import edu.ncsu.csc316.surveillance.dsa.DSAFactory;
import edu.ncsu.csc316.surveillance.dsa.DataStructure;

/**
 * ReportManager class handles generating reports based on surveillance data.
 * It provides methods to get calls by person and to get people covered by a warrant.
 */
public class ReportManager {

    /**
     * The SurveillanceManager instance used to manage the surveillance data.
     */
    private SurveillanceManager manager;

    /**
     * Constructs a ReportManager using the specified people and call files with the default data structure.
     * 
     * @param peopleFile the file containing people data
     * @param callFile the file containing call data
     * @throws FileNotFoundException if either file is not found
     */
    public ReportManager(String peopleFile, String callFile) throws FileNotFoundException {
        this(peopleFile, callFile, DataStructure.UNORDEREDLINKEDMAP);
    }

    /**
     * Constructs a ReportManager using the specified people and call files with the specified data structure.
     * 
     * @param peopleFile the file containing people data
     * @param callFile the file containing call data
     * @param mapType the type of data structure to use for storing data
     * @throws FileNotFoundException if either file is not found
     */
    public ReportManager(String peopleFile, String callFile, DataStructure mapType) throws FileNotFoundException {
        manager = new SurveillanceManager(peopleFile, callFile, mapType);
        DSAFactory.setListType(DataStructure.ARRAYBASEDLIST);
        DSAFactory.setMapType(mapType);
    }

    /**
     * Constructs a ReportManager using the specified SurveillanceManager.
     * 
     * @param manager the SurveillanceManager to use
     */
    public ReportManager(SurveillanceManager manager) {
        this.manager = manager;
    }

    /**
     * Generates a report of calls involving each person.
     * 
     * @return a string report of calls by person
     */
    public String getCallsByPerson() {
        Map<String, List<Call>> map = manager.getCallsByPerson();
        Map<String, Person> people = manager.getPeople();
        StringBuilder result = new StringBuilder();

        if (map.isEmpty()) {
            return "No calls exist in the call logs.";
        }

        for (Map.Entry<String, List<Call>> entry : map.entrySet()) {
            String phoneNumber = entry.getKey();
            Person person = people.get(phoneNumber);
            if (person != null) {
                result.append(String.format("Calls involving %s (%s %s):\n", phoneNumber, person.getFirst(), person.getLast()));
            } else {
                result.append(String.format("Calls involving %s (Unknown Person):\n", phoneNumber));
            }
            for (Call call : entry.getValue()) {
                result.append("  ").append(call.toString()).append("\n");
            }
        }
        return result.toString();
    }

    /**
     * Generates a report of people covered by a warrant originating from a specific phone number.
     * 
     * @param hops the number of hops for the warrant
     * @param originPhoneNumber the originating phone number
     * @return a string report of people covered by the warrant
     */
    public String getPeopleCoveredByWarrant(int hops, String originPhoneNumber) {
        Map<String, Integer> map = manager.getPeopleByHop(originPhoneNumber);
        Map<String, Person> people = manager.getPeople();
        StringBuilder result = new StringBuilder();

        if (map.isEmpty()) {
            return "No calls exist in the call logs.";
        }

        Person originPerson = people.get(originPhoneNumber);
        if (originPerson != null) {
            result.append(String.format("Phone numbers covered by a %d-hop warrant originating from %s (%s %s):\n",
                    hops, originPhoneNumber, originPerson.getFirst(), originPerson.getLast()));
        } else {
            result.append(String.format("Phone numbers covered by a %d-hop warrant originating from %s (Unknown Person):\n", hops, originPhoneNumber));
        }

        for (Map.Entry<String, Integer> entry : map.entrySet()) {
            if (entry.getValue() <= hops) {
                String phoneNumber = entry.getKey();
                Person person = people.get(phoneNumber);
                if (person != null) {
                    result.append(String.format("%d-hop: %s (%s %s)\n", entry.getValue(), phoneNumber, person.getFirst(), person.getLast()));
                } else {
                    result.append(String.format("%d-hop: %s (Unknown Person)\n", entry.getValue(), phoneNumber));
                }
            }
        }
        return result.toString();
    }

}