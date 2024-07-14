package edu.ncsu.csc316.surveillance.manager;

import java.io.FileNotFoundException;


import edu.ncsu.csc316.dsa.list.List;
import edu.ncsu.csc316.dsa.map.Map;
import edu.ncsu.csc316.surveillance.data.Call;
import edu.ncsu.csc316.surveillance.data.Person;
import edu.ncsu.csc316.surveillance.dsa.Algorithm;
import edu.ncsu.csc316.surveillance.dsa.DSAFactory;
import edu.ncsu.csc316.surveillance.dsa.DataStructure;

public class ReportManager {

	private SurveillanceManager manager;
	
	// Add any additional fields, as needed

	public ReportManager(String peopleFile, String callFile) throws FileNotFoundException {
		this(peopleFile, callFile, DataStructure.UNORDEREDLINKEDMAP);
	}

	public ReportManager(String peopleFile, String callFile, DataStructure mapType) throws FileNotFoundException {
		manager = new SurveillanceManager(peopleFile, callFile, mapType);
		DSAFactory.setListType(DataStructure.ARRAYBASEDLIST);
		DSAFactory.setComparisonSorterType(Algorithm.QUICKSORT);
		DSAFactory.setNonComparisonSorterType(Algorithm.RADIX_SORT);
		DSAFactory.setMapType(mapType);
		// Add any additional initialization code, as needed
	}
	
    public ReportManager(SurveillanceManager manager) {
        this.manager = manager;
        DSAFactory.setListType(DataStructure.ARRAYBASEDLIST);
        DSAFactory.setComparisonSorterType(Algorithm.QUICKSORT);
        DSAFactory.setNonComparisonSorterType(Algorithm.RADIX_SORT);
    }
    
	public String getCallsByPerson() {
        Map<String, List<Call>> map = manager.getCallsByPerson();
        Map<String, Person> people = manager.getPeople();
        StringBuilder result = new StringBuilder();
        for (Map.Entry<String, List<Call>> entry : map.entrySet()) {
            String phoneNumber = entry.getKey();
            Person person = people.get(phoneNumber);
            result.append(String.format("Calls involving %s (%s %s):\n", phoneNumber, person.getFirst(), person.getLast()));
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
        result.append(String.format("Phone numbers covered by a %d-hop warrant originating from %s (%s %s):\n", 
            hops, originPhoneNumber, people.get(originPhoneNumber).getFirst(), people.get(originPhoneNumber).getLast()));
        for (Map.Entry<String, Integer> entry : map.entrySet()) {
            if (entry.getValue() <= hops) {
                String phoneNumber = entry.getKey();
                Person person = people.get(phoneNumber);
                result.append(String.format("%d-hop: %s (%s %s)\n", entry.getValue(), phoneNumber, person.getFirst(), person.getLast()));
            }
        }
        return result.toString();
	}

}

