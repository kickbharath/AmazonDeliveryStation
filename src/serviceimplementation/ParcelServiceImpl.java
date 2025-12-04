package serviceimplementation;


import java.util.List;

import java.util.Objects;

import buffersource.Parcel;
import entity.ParcelTrackingResponse;
import enums.ParcelStatus;
import enums.ReceivedParcels;
import enums.RejectedParcels;
import myexcepions.InvalidTrackingId;
import myexcepions.NullBufferList;
import myexcepions.NullParcelException;
import myexcepions.RepositoryException;
import repo.ParcelRepository;
import repoimplementation.ParcelRepositoryImpl;
import services.ParcelService;
import utilities.UtilClass;

import java.util.ArrayList;
public class ParcelServiceImpl implements ParcelService{
    // Creating repository object to perform DB operations for parcels
	ParcelRepository parcelRepository=new ParcelRepositoryImpl();

	@Override
	public void receivePackages(List<Parcel> bufferList) throws NullParcelException, RepositoryException 
	{
        // Iterating on copy of list to avoid ConcurrentModificationException during removal
		for(Parcel parcel : new ArrayList<>(bufferList))
		{
            // Validating whether incoming parcel is correct or wrong
			boolean validation= UtilClass.validataParcel(parcel);
			
			if(validation == true && parcel.getParcelStatus()==ParcelStatus.AT_DELIVERY_STATION)
			{
                // Marking parcel as received before inserting into repository
				parcel.setParcelStatus(ParcelStatus.RECEIVED);
				try {
					boolean parcelInserted=parcelRepository.insertParcel(parcel);
                    // Logging insertion result
					if(parcelInserted)
						System.out.println("Parcel Inserted Successfully");
					else
	                    System.out.println("Insert failed for → " + parcel.getTrackingId());
				} catch (RepositoryException e) {
                    // Handles duplicate or repository errors
					System.out.println(e.getMessage());
				}			
			}
			else
			{
                // Parcel is invalid, so moving to rejected buffer

				try {
					parcel.setParcelStatus(ParcelStatus.REJECTED);
					moveToRejectedBuffer(parcel);
				} catch (NullParcelException e) {
	                System.out.println("Repository Issue occurred while rejecting parcel → " + parcel.getTrackingId());
				}
			}
			
		}
        // Clearing buffer after processing all parcels

//		bufferList.clear();

	}
    // Moves invalid or rejected parcels into rejected repository

//	@Override
	public boolean moveToRejectedBuffer(Parcel parcel) throws NullParcelException, RepositoryException  {
		try {
		    boolean insertionStatus = parcelRepository.insertRejectedParcel(parcel);
            // Message only when insertion failed (duplicate entry condition usually)
		    if (!insertionStatus) {
		        System.out.println("Failed to insert into Rejected buffer → " + parcel.getTrackingId());
		    }
		    return insertionStatus;
		} catch (RepositoryException e) {
            // Handling already existing parcel scenario
		    System.out.println("⚠ Parcel already exists in rejected buffer → " + parcel.getTrackingId());
		}
		return false;

		
	}


	@Override
	public void assignstowBagId(List<ReceivedParcels> receivedParcelList) throws RepositoryException {
		if(!receivedParcelList.isEmpty())
			for(ReceivedParcels parcel :receivedParcelList )
			{
                // Checking to avoid duplicate stow or stow after assigning to DA
				if(parcel.getParcelStatus()==ParcelStatus.STOWED || parcel.getParcelStatus()==ParcelStatus.OUT_FOR_DELIVERY )
				{
					System.out.println("Parcel already Stowed for Parcel trackingId : " + parcel.getTrackingId() + " And its current Status is " + parcel.getParcelStatus());
				}
				else {
					// Updating status to STOWED before inserting
					if (parcel.getParcelStatus() == ParcelStatus.OUT_FOR_DELIVERY)
						continue;
					else {
						parcel.setParcelStatus(ParcelStatus.STOWED);
						boolean stowStatus = parcelRepository.assignStowBagId(parcel);
						// UI result message
						if (stowStatus == true)
							System.out.println("Stowed Successfully");

						else
							System.out.println("Stow unsuccessful for " + parcel.toString());
					}
				}
			}
	}
	
	public ParcelTrackingResponse trackParcelByTrackinId(int trackingId) throws InvalidTrackingId, RepositoryException
	{
        // Searching in Received parcels repository

		try {
			ReceivedParcels parcel1 = parcelRepository.searchInReceivedParcelsRepo(trackingId);
			if (parcel1 != null)
				return new ParcelTrackingResponse(parcel1.getTrackingId(), parcel1.getParcelName(),
						parcel1.getParcelStatus().toString(), parcel1.getLocation());
		} catch (RepositoryException e) {
		}
        // Searching in general parcels repository

		try {
			Parcel parcel2 = parcelRepository.searchInParcelRepo(trackingId);
			if (parcel2 != null)
				return new ParcelTrackingResponse(parcel2.getTrackingId(), parcel2.getParcelName(),
						parcel2.getParcelStatus().toString(), parcel2.getLocation());
		} catch (RepositoryException e) {
		}
        // Searching in rejected parcel repository

		try {
			RejectedParcels parcel3 = parcelRepository.searchInRejectedParcelsRepo(trackingId);
			if (parcel3 != null)
				return new ParcelTrackingResponse(parcel3.getTrackingId(), parcel3.getParcelName(),
						parcel3.getParcelStatus().toString(), parcel3.getLocation());
		} catch (RepositoryException e) {
		}
        // If not found in any repo -> invalid trackingId
		throw new InvalidTrackingId("Invalid Parcel Tracking Id", trackingId);

	}
	
    // Returns all rejected parcels

	public List<RejectedParcels> viewRejectedBuffer() throws NullBufferList, RepositoryException {

		List<RejectedParcels> listOfrejectedParcels = parcelRepository.getAllRejectedParcels();
        // Throwing custom exception if no rejected parcels exist
			if (listOfrejectedParcels.isEmpty())
				throw new NullBufferList("NO packages found As Rejected!!!");
		

		return listOfrejectedParcels;
	}
    // Returns all received parcels
	public List<ReceivedParcels> viewReceivedBuffer() throws RepositoryException, NullBufferList
	{
		List<ReceivedParcels> listOfreceivedParcels=parcelRepository.getAllReceivedParcels();
		
        // Throwing custom exception if no received parcels exist
			if (listOfreceivedParcels.isEmpty())
				throw new NullBufferList("NO packages found As Received!!!");
		 
		return listOfreceivedParcels;
	}

	@Override
	public List<Parcel> viewBuffer() throws RepositoryException, NullBufferList {
		// TODO Auto-generated method stub
		List<Parcel> listOfParcels = parcelRepository.getAllParcels();
		// Throwing custom exception if buffer is completely empty
		if (listOfParcels.isEmpty())
			throw new NullBufferList("Buffer Not found!!!");

		return listOfParcels;

	}

	@Override
	public void exitApplication() {
		// TODO Auto-generated method stub
		System.out.println("Application Closed!!");
		System.exit(0);
		
	}
    // Assigns parcels (status = STOWED) to Delivery Agents (DA)
	public List<ReceivedParcels> assignStowBagToDeliveryAgent(List<ReceivedParcels> parcelList) 
	{
		List<ReceivedParcels> assignedParcel=new ArrayList<>();
		if(!parcelList.isEmpty())
		{

			for (ReceivedParcels parcel : parcelList) 
			{
				try {
                    // Prevent assigning same parcel twice to DA
					if(parcel.getParcelStatus()==ParcelStatus.OUT_FOR_DELIVERY)
					{
						System.out.println("Parcel already assigned to DA and OUT_FOR_DELIVERY for Parcel tracking Id" + parcel.getTrackingId() );
					}		
                    // Repository will assign DAId & update status = OUT_FOR_DELIVERY
					else {
					ReceivedParcels result = parcelRepository.assignParcelsToDAs(parcel.getTrackingId());
					
                    // Adding assigned parcel to response list
					if (result != null)
						assignedParcel.add(result);
					}
					
				} catch (RepositoryException e) {
					System.out.println("⚠ Could not assign Parcel (TrackingId: " + parcel.getTrackingId() + ") → "
							+ e.getMessage());
					// continue without stopping remaining parcels
				}
			}

		}
		
		return assignedParcel;
		 
		
	}
    // Mark parcels as delivered and return successfully delivered items
	public List<ReceivedParcels> markDelivered(List<ReceivedParcels> parcelList) 
	{
		List<ReceivedParcels> deliveredParcels=new ArrayList<>();
		if(!parcelList.isEmpty())
		{
			
			
			for (ReceivedParcels parcel : parcelList) {
				try {
                    // Null safety — avoid crashing due to null parcel
					if (Objects.isNull(parcel)) {
						System.out.println("⚠ Skipped: Null parcel in list");
						continue;
					}
                    // Update status in DB & retrieve final parcel object
					ReceivedParcels receivedParcel = parcelRepository
							.updateParcelStatusAsDelivered(parcel.getTrackingId());
                    // Add to response list only when update was successful
					if (!Objects.isNull(receivedParcel))
						deliveredParcels.add(receivedParcel);
				}

				catch (RepositoryException e) {
					System.out.println(
							"⚠ Failed to deliver → " + parcel.getTrackingId() + " | Reason: " + e.getMessage());
					continue; // keep processing next parcels
				}
			}
		}
		
		return deliveredParcels;
	}

	
	


}
