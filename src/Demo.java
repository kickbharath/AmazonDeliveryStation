import java.util.ArrayList;

import java.util.List;
import java.util.Scanner;

import buffersource.Parcel;
import entity.ParcelTrackingResponse;
import enums.ReceivedParcels;
import enums.RejectedParcels;
import myexcepions.EmptyBagException;
import myexcepions.InvalidParcelFound;
import myexcepions.InvalidTrackingId;
import myexcepions.NullBufferList;
import myexcepions.NullParcelException;
import myexcepions.RepositoryException;
import services.ParcelService;
import serviceimplementation.ParcelServiceImpl;
import utilities.UtilClass;
/**
 * Demo class acts as the entry point of the project.
 * It provides a menu-driven interface to execute parcel processing operations.
 */
public class Demo {

	public static void main(String[] args) throws RepositoryException, InvalidParcelFound  
{
        // Service layer instance responsible for business logic operations
		ParcelService parcelService=new ParcelServiceImpl();
		System.out.println("Project begins here");
		Scanner sc=new Scanner(System.in);
	
        // Lists to maintain different workflow states
		List<Parcel> bufferList=new ArrayList<>();					//Raw Downloaded Parcels
		List<ReceivedParcels> receivedParcelsList=new ArrayList<>();//Valid parcels
		List<RejectedParcels> rejectedParcelsList=new ArrayList<>();//Invalid Parcels
		
        // Infinite loop to keep the menu running
		while(true)
		{
			UtilClass.menu();// Display menu options to the user
			int menuOption = UtilClass.acceptMenuOption(sc);// Accept user selection
			try {
				switch (menuOption) {

//				Move parcels from Buffer → Received / Rejected
				case 2: {
					if (bufferList == null || bufferList.isEmpty())
						throw new NullBufferList("No parcels available in Buffer to process!, Pls download the Buffer the Buffer List first");

					try {
						parcelService.receivePackages(bufferList);
					} catch (NullParcelException e) {
						System.out.println(e.getMessage());
					}
					
					System.out.println("Parcels received Successfully");
					break;
				}
//				 Assign Stow Bag IDs to received parcels
				case 5: {
					if (receivedParcelsList == null || receivedParcelsList.isEmpty())
						throw new NullBufferList("No parcels available to assign Stow Bag Id!");

					try {
						
						parcelService.assignstowBagId(receivedParcelsList);
					} catch (RepositoryException e) {
						e.printStackTrace();
					}
					System.out.println("Stow Bag IDs Assigned Successfully");
					break;
				}
//				View rejected parcels
				case 4: {
					System.out.println("View Rejected Buffer");
					try {
						rejectedParcelsList = parcelService.viewRejectedBuffer();
					} catch (RepositoryException e) {
						System.out.println(e.getMessage());
					}
					System.out.println("Viewing " + rejectedParcelsList.size() + " Parcels");
					rejectedParcelsList.forEach(System.out::println);
					break;
				}
//				View list of successfully received parcels
				case 3: {
					System.out.println("View Received Buffer");
					try {
						receivedParcelsList = parcelService.viewReceivedBuffer();
					} catch (RepositoryException e) {
						System.out.println(e.getMessage());
					}
					System.out.println("Viewing " + receivedParcelsList.size() + " Parcels");
					receivedParcelsList.forEach(System.out::println);
					break;
				}

				//Download and view the Buffer list of parcels
				case 1: {
					System.out.println(bufferList);//added this for degguing purpose
					System.out.println("Downloading and Viewing Buffer List");
					try {
						bufferList = parcelService.viewBuffer();
					
					System.out.println("Buffer List is Downloaded");
					if (bufferList == null || bufferList.isEmpty()) {
						
				        System.out.println("Buffer is empty. Nothing to view.");
				        break;
				    }
					System.out.println("Viewing " + bufferList.size() + " Parcels");
					bufferList.forEach(System.out::println);
					
					}
					catch (NullBufferList | RepositoryException e) {
							System.out.println(e.getMessage());
							
					}
					break;
				}

//				Exit application safely
				case 8: {
					parcelService.exitApplication();
					return;
				}
//				Track parcel using Tracking ID
				case 7: {
					System.out.println("Showing the parcel");
					int trackingId = UtilClass.acceptTrackingId(sc);
					
					if (trackingId != 0) {
						ParcelTrackingResponse p = null;
						try {
							p = parcelService.trackParcelByTrackinId(trackingId);
							

							if (p != null)
								System.out.println(p);
						} catch (RepositoryException e) {
							System.out.println(e.getMessage());
						}
						
					}
					break;
				}
//				Assign parcels to Delivery Agents based on location
				case 6: {
					System.out.println("Assigning the Parcels to the DAs");
					try {
					if (receivedParcelsList == null || receivedParcelsList.isEmpty())
						throw new EmptyBagException("No parcels available to assign to Delivery Agents!");

					List<ReceivedParcels> assignedParcels = parcelService.assignStowBagToDeliveryAgent(receivedParcelsList);
					if (assignedParcels.isEmpty())
						System.out.println("No parcels assigned to any Delivery Agent");
					else
						assignedParcels.forEach(System.out::println);
					}
					catch(NullBufferList | RepositoryException | EmptyBagException e)
					{
						System.out.println(e.getMessage());
					}

					break;
				}
//				Mark received parcels as Delivered
				case 9: {
					System.out.println("Delivered Parcels are");
					try {
						if (receivedParcelsList == null || receivedParcelsList.isEmpty())
				            throw new NullBufferList("No parcels to be Delivered!!!");
						

					List<ReceivedParcels> parcelList = new ArrayList<>();
					
						parcelList = parcelService.markDelivered(receivedParcelsList);
						
						if (parcelList.isEmpty())
							System.out.println("No Parcels Delivered");
						else
							parcelList.forEach(System.out::println);
					} catch (NullBufferList | NullParcelException | RepositoryException e) {
						System.out.println("⚠ " + e.getMessage());
					}
					

					break;
				}

				}
			}
			catch (NullBufferList | InvalidTrackingId   e) {
				System.out.println(e.getMessage());
			}
			
		}

}

}
