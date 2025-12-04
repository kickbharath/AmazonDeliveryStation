package utilities;

import java.util.Scanner;





import buffersource.Parcel;
import myexcepions.InvalidTrackingId;

/**
 * Utility class that provides helper methods for user input,
 * parcel validation, and tracking ID validation.
 */
public class UtilClass {
	/**
     * Displays the application menu to the user.
     * Each option corresponds to the actions available in the delivery workflow.
     */
	public static void  menu()
	{
		System.out.println("=== Amazon Delivery Station Operations ===");
		System.out.println("1. Download Buffer List and View");				//Fetch Raw Buffer
		System.out.println("2. Receive Packages");							//Validate → move to Received / Rejected buffer
		System.out.println("3. View All Received Buffer");					//Display validated parcels
		System.out.println("4. View All Rejected Buffer");					//Display rejected parcels
		System.out.println("5. Assign a Stow Bag Id tp  parcels");			// Add a StowBagId for routing
		System.out.println("6. Assign Packages to Delivery Associate");		// Assign parcels to delivery agents
		System.out.println("7. Track Parcel By Tracking Id");				//Track a parcel using ID
		System.out.println("9. Deliver Parcels to the Customers");			// Update delivery status
		System.out.println("8. Exit");										//exit Application
	}
	
	 /**
     * Reads user-selected menu number, validates range between 1 and 9.
     * Prompts again if invalid input.
     *
     * @param sc Scanner object for input
     * @return valid operation number
     */
	
	public static int acceptMenuOption(Scanner sc) {

		System.out.println("Enter any operation Number from 1 to 9: ");
		
        // If user entered invalid menu option, re-prompt
		int opNum=sc.nextInt();
		if(opNum<1 || opNum>9) {
			System.out.println("Operation is not available for " + opNum +" Pls Re-enter the valid operation");
			acceptMenuOption(sc);   // Recursively call until valid input is entered
		}
		
		return opNum;
	}

	/**
     * Validates all the attributes of a Parcel object.
     * Used while receiving parcels to check correctness of data.
     *
     * @param parcel Parcel object to validate
     * @return true if valid, otherwise false
     */
	
	
	public static boolean validataParcel(Parcel parcel) 
	{
			
		if(parcel==null)
			return false;
		
        // Parcel name must be alphabetic, length 3–50
		if(parcel.getParcelName()==null||!parcel.getParcelName().matches("[A-Za-z ]{3,50}"))
		{
			return false;
		}
		
        // Quantity allowed between 0 and 10
		if(parcel.getQuantity()<0 || parcel.getQuantity()>10)
			return false;
		
        // Contact must be a 10-digit Indian mobile number starting with 6–9
		if(!parcel.getContact().matches("[6-9][0-9]{9}"))
			return false;
		
        // Location should not be blank
		if(parcel.getLocation()==null || parcel.getLocation().isEmpty())
			return false;
		
        // Tracking ID must be 3-digit (100–999)
		if(parcel.getTrackingId()<100 || parcel.getTrackingId()>999)
			return false;
		
		return true;
	}
	
	/**
     * Validates a tracking ID and throws an exception if invalid.
     *
     * @param trackingId 3-digit tracking ID
     * @return true if valid
     * @throws InvalidTrackingId if tracking ID is outside valid range
     */
	public static boolean validateTrackingId(int trackingId) throws InvalidTrackingId
	{
        // ⚠ BUG FOUND in original condition — (trackingId < 100 && trackingId > 999) can never be true
		if(trackingId<100 || trackingId>999)
			throw new InvalidTrackingId("Invalid Tracking Id Entered!!",trackingId);
		return true;
		
	}
	 /**
     * Prompts user to enter a tracking ID and keeps asking until valid.
     * Performs number validation and range validation.
     *
     * @param sc Scanner object
     * @return valid tracking ID
     * @throws InvalidTrackingId if validateTrackingId() detects range error
     */
	
	public static int acceptTrackingId(Scanner sc) throws InvalidTrackingId {
		while (true) {
			System.out.println("Enter a 3-digit tracking ID:");
            // Accept only numbers
			if (!sc.hasNextInt()) {
				System.out.println("❌ Invalid input — numbers only!");
				sc.next(); // clear wrong input
				continue;
			}

			int trackingId = sc.nextInt();
			
            // Validate range
			if (validateTrackingId(trackingId)) {
				return trackingId;
			}
		}
	}

	
	
}
