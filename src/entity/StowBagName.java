package entity;

import java.util.ArrayList;

import java.util.List;

import enums.Destinations;
import enums.ReceivedParcels;

public class StowBagName {
	private int stowBagId;
	private Destinations destinationName;
	private int destinationId;
	private int pinCode;
	private List<ReceivedParcels> parcels = new ArrayList<>();
}	
