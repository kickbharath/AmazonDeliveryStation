package myexcepions;

public class InvalidParcelFound extends Exception {
	private static final long serialVersionUID = 1L;
	public InvalidParcelFound(String message,int trackingId)
	{
		super(message+trackingId);
	}
	
}
