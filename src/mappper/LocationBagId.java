package mappper;

import java.util.HashMap;

import enums.ReceivedParcels;

public class LocationBagId {
	ReceivedParcels receivedParcel = new ReceivedParcels();

	public void mapsLocation() {
		HashMap<String, Integer> map = new HashMap<>();
		map.put("Bangalore", 101);
		map.put("Hyderabad", 102);
		map.put("Chennai", 103);
		map.put("Mumbai", 104);
		map.put("Delhi", 105);
		map.put("Pune", 106);
		map.put("Kolkata", 107);
		map.put("Jaipur", 108);
		map.put("Ahmedabad", 109);
		map.put("Lucknow", 110);
	}
}
