package edu.ncsu.csc316.surveillance.manager;

import java.io.FileNotFoundException;
import java.time.format.DateTimeFormatter;
import edu.ncsu.csc316.surveillance.dsa.Algorithm;
import edu.ncsu.csc316.surveillance.dsa.DSAFactory;
import edu.ncsu.csc316.surveillance.dsa.DataStructure;

public class ReportManager {

	private SurveillanceManager manager;
	private final DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("M/d/yyyy");
	private final DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("H:mm:ss a");
	
	// Add any additional fields, as needed

	public ReportManager(String peopleFile, String callFile) throws FileNotFoundException {
		this(peopleFile, callsFile, /* Set your data structure for the map */);
	}

	public ReportManager(String peopleFile, String callFile, DataStructure mapType) throws FileNotFoundException {
		manager = new SurveillanceManager(peopleFile, callFile, mapType);
		DSAFactory.setListType(/* Set your data structure for the list */);
		DSAFactory.setComparisonSorterType(/* Set your comparison-based sorting algorithm */);
		DSAFactory.setNonComparisonSorterType(/* Set your non-comparison-based sorting algorithm */);
		DSAFactory.setMapType(mapType);
		// Add any additional initialization code, as needed
	}

	public String getCallsByPerson() {
        // TODO: Complete this method
	}

	public String getPeopleCoveredByWarrant(int hops, String originPhoneNumber) {
        // TODO: Complete this method
	}

    // Add other private helper methods, inner classes, etc. as needed
}

