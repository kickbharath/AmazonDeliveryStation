package enums;

import java.util.Date;

import buffersource.Parcel;

public class ReceivedParcels extends Parcel{
	public ReceivedParcels()
	{
		
	}
	private String parcelName;
	private int trackingId;
	private String location;
	private Date bookingDate;
	private int quantity;
	private ParcelStatus parcelStatus;
	private String contact;
	private int stowBagId;
	private int daWorkingId;
	private Date deliveryDate;

	public Date getDeliveryDate() {
		return deliveryDate;
	}

	public void setDeliveryDate(Date deliveryDate) {
		this.deliveryDate = deliveryDate;
	}

	public int getDaWorkingId() {
		return daWorkingId;
	}

	public void setDaWorkingId(int daWorkingId) {
		this.daWorkingId = daWorkingId;
	}

	public int getStowBagId() {
		return stowBagId;
	}
	
	public String getParcelName() {
		return parcelName;
	}
	public void setParcelName(String parcelName) {
		this.parcelName = parcelName;
	}
	public int getTrackingId() {
		return trackingId;
	}
	public void setTrackingId(int trackingId) {
		this.trackingId = trackingId;
	}
	public String getLocation() {
		return location;
	}
	public void setLocation(String location) {
		this.location = location;
	}
	public Date getBookingDate() {
		return bookingDate;
	}
	public void setBookingDate(Date bookingDate) {
		this.bookingDate = bookingDate;
	}
	public int getQuantity() {
		return quantity;
	}
	public void setQuantity(int quantity) {
		this.quantity = quantity;
	}
	public ParcelStatus getParcelStatus() {
		return parcelStatus;
	}
	public void setParcelStatus(ParcelStatus parcelStatus) {
		this.parcelStatus = parcelStatus;
	}
	public String getContact() {
		return contact;
	}
	public void setContact(String contact) {
		this.contact = contact;
	}
////	
	public void setStowBagId(int stowBagId) {
		this.stowBagId = stowBagId;
	}
////	
	@Override
	public String toString() {
		return "Parcel [parcelName=" + parcelName + ", trackingId=" + trackingId + ", location=" + location
				+ ", bookingDate=" + bookingDate + ", quantity=" + quantity + ", parcelStatus=" + parcelStatus
				+ ", contact=" + contact + ", stowBagId=" + stowBagId +  ", workerId="+daWorkingId+"]";
	}
	

	

}
