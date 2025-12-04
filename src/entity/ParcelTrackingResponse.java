package entity;

public class ParcelTrackingResponse {

	 private int trackingId;
	    private String parcelName;
	    private String status;
	    private String location;
	    private String message;
		public ParcelTrackingResponse(int trackingId, String parcelName, String status, String location) {
			super();
			this.trackingId = trackingId;
			this.parcelName = parcelName;
			this.status = status;
			this.location = location;
			
		}
		public int getTrackingId() {
			return trackingId;
		}
		public void setTrackingId(int trackingId) {
			this.trackingId = trackingId;
		}
		public String getParcelName() {
			return parcelName;
		}
		public void setParcelName(String parcelName) {
			this.parcelName = parcelName;
		}
		public String getStatus() {
			return status;
		}
		public void setStatus(String status) {
			this.status = status;
		}
		public String getLocation() {
			return location;
		}
		public void setLocation(String location) {
			this.location = location;
		}
		public String getMessage() {
			return message;
		}
		public void setMessage(String message) {
			this.message = message;
		}
		@Override
		public String toString() {
			return "ParcelTrackingResponse [trackingId=" + trackingId + ", parcelName=" + parcelName + ", status="
					+ status + ", location=" + location + ", message=" + message + "]";
		}
	    public ParcelTrackingResponse(String message)
	    {
	    	this.message = message;
	    }
}
