package myexcepions;

public class InvalidTrackingId extends Exception {
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public InvalidTrackingId(String message,int trackingId)
	{
		super(message+trackingId);
	}
}
