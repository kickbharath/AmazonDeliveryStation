package myexcepions;

public class EmptyBagException extends Exception{
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public EmptyBagException(String message)
	{
		super(message);
	}
}
