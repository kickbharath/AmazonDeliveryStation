package enums;

public enum ParcelStatus {
	

	    // Buffer source stage
	    AT_DELIVERY_STATION,   // Freshly arrived (default)
	    RECEIVED,              // Validated and accepted
	    REJECTED,              // Failed validation

	    // Internal operational stage
	    STOWED,                // Put in shelf/rack
	    ASSIGNED,              // Assigned to Delivery Associate

	    // Delivery stage
	    OUT_FOR_DELIVERY,      // Delivery associate picked it
	    DELIVERED              // Final state
	

}
