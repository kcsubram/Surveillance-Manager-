package edu.ncsu.csc316.surveillance.manager;

import java.io.FileNotFoundException;

import edu.ncsu.csc316.dsa.list.List;
import edu.ncsu.csc316.dsa.map.Map;
import edu.ncsu.csc316.surveillance.data.Call;
import edu.ncsu.csc316.surveillance.data.Person;
import edu.ncsu.csc316.surveillance.dsa.DSAFactory;
import edu.ncsu.csc316.surveillance.dsa.DataStructure;

public class ReportManager {

    private SurveillanceManager manager;

    public ReportManager(String peopleFile, String callFile) throws FileNotFoundException {
        this(peopleFile, callFile, DataStructure.UNORDEREDLINKEDMAP);
    }

    public ReportManager(String peopleFile, String callFile, DataStructure mapType) throws FileNotFoundException {
        manager = new SurveillanceManager(peopleFile, callFile, mapType);
        DSAFactory.setListType(DataStructure.ARRAYBASEDLIST);
        DSAFactory.setMapType(mapType);
    }

    public ReportManager(SurveillanceManager manager) {
        this.manager = manager;
    }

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