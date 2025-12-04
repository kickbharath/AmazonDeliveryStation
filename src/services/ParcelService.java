package services;

import java.util.List;

import buffersource.Parcel;
import entity.ParcelTrackingResponse;
import enums.ReceivedParcels;
import enums.RejectedParcels;
import myexcepions.InvalidParcelFound;
import myexcepions.InvalidTrackingId;
import myexcepions.NullBufferList;
import myexcepions.NullParcelException;
import myexcepions.RepositoryException;

public interface ParcelService {
	public void receivePackages(List<Parcel> bufferList)throws NullParcelException, RepositoryException, InvalidTrackingId, InvalidParcelFound;
	public boolean moveToRejectedBuffer(Parcel parcel)throws NullParcelException, RepositoryException;
	public void assignstowBagId(List<ReceivedParcels> receivedParcelList) throws RepositoryException;
//	public void assignPackagesToDA();
//	public void trackPackage();
	public List<ReceivedParcels> assignStowBagToDeliveryAgent(List<ReceivedParcels> parcelList) throws NullBufferList, RepositoryException;

	public ParcelTrackingResponse trackParcelByTrackinId(int trackingId)throws InvalidTrackingId ,RepositoryException;
	public List<Parcel> viewBuffer() throws RepositoryException, NullBufferList;
	public List<ReceivedParcels> viewReceivedBuffer()throws RepositoryException, NullBufferList;
	public List<RejectedParcels> viewRejectedBuffer()throws NullBufferList, RepositoryException ;
	public List<ReceivedParcels> markDelivered(List<ReceivedParcels> parcelList)throws NullParcelException, RepositoryException;
	public void exitApplication();
}
