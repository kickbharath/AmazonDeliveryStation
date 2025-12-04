package repo;

import java.util.List;

import buffersource.Parcel;

import enums.ReceivedParcels;
import enums.RejectedParcels;
import myexcepions.NullParcelException;
import myexcepions.RepositoryException;


public interface ParcelRepository {
	
	    public boolean insertParcel(Parcel parcel) throws RepositoryException;          // when received
	    public boolean insertRejectedParcel(Parcel parcel)throws NullParcelException,RepositoryException;  // add to rejected buffer
//	    public void deleteParcel();          // when stowed (removed)
//	    public void findParcelByTrackingId();// for tracking
	    public boolean assignStowBagId(ReceivedParcels parcel) throws RepositoryException;
	    public List<ReceivedParcels> getAllReceivedParcels()throws RepositoryException;
	    public List<RejectedParcels> getAllRejectedParcels()throws RepositoryException;
	    public List<Parcel> getAllParcels() throws RepositoryException;   
	    public ReceivedParcels searchInReceivedParcelsRepo(int trackingId)throws RepositoryException ;
	    public Parcel searchInParcelRepo(int trackingId)throws RepositoryException;
	    public RejectedParcels searchInRejectedParcelsRepo(int trackingId)throws RepositoryException;
	    public  ReceivedParcels assignParcelsToDAs(int trackingId)throws RepositoryException;
	    public ReceivedParcels updateParcelStatusAsDelivered(int trackingId) throws RepositoryException;
}

	
