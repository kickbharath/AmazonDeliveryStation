package repoimplementation;

import java.sql.Connection;

import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import buffersource.Parcel;
import enums.ParcelStatus;
import enums.ReceivedParcels;
import enums.RejectedParcels;
import myexcepions.NullParcelException;
import myexcepions.RepositoryException;
import repo.ParcelRepository;

 

public class ParcelRepositoryImpl implements ParcelRepository
{
	 // JDBC connection details
	private static final String driver_Name= "com.mysql.cj.jdbc.Driver";
	private final String Url_Name="jdbc:mysql://localhost:3306/amazonDeliveryStation";
	private final String userName="root";
	private final String passWord="Bharath@365";
	ReceivedParcels receivedParcels = new ReceivedParcels();
    // Static block to load JDBC driver
	static {
	    try {
	        Class.forName(driver_Name);
	    } catch (ClassNotFoundException e) {
	        e.printStackTrace();
	    }
	}

    // ========================= INSERT PARCELS =========================

	@Override
	public boolean insertParcel(Parcel parcel) throws RepositoryException 
	{
		
		if (parcel == null)
	        throw new RepositoryException("Parcel cannot be NULL while inserting into Received Buffer");
        // Check if parcel with same trackingId already exists

		boolean isNotPresent = isNotPresentInReceivedBuffer(parcel.getTrackingId());
		
	    if (!isNotPresent)
	        throw new RepositoryException("Tracking ID already exists in Received Buffer: " + parcel.getTrackingId());
	    
		
			
//			ReceivedParcels receivedParcel = new ReceivedParcels();
			String sql = "insert into ReceivedParcel(parcelName,trackingId,location,bookingDate,quantity,parcelStatus,contact)\r\n"
					+ "values\r\n" + "(?,?,?,?,?,?,?);";
			
			
			 try (Connection connection = DriverManager.getConnection(Url_Name, userName, passWord);
		             PreparedStatement preparedStatement = connection.prepareStatement(sql)){
				
	            // Set parcel data
				preparedStatement.setString(1, parcel.getParcelName());
				preparedStatement.setInt(2, parcel.getTrackingId());
				preparedStatement.setString(3, parcel.getLocation());
				preparedStatement.setDate(4, new java.sql.Date(parcel.getBookingDate().getTime()));
				preparedStatement.setInt(5, parcel.getQuantity());
				preparedStatement.setString(6, parcel.getParcelStatus().toString());
				preparedStatement.setString(7, parcel.getContact());
				
	            // Execute insert
				int updated=preparedStatement.executeUpdate();
				
				return updated > 0;
			
			} catch (SQLException e) {
				throw new RepositoryException("Database error while inserting parcel — " + e.getMessage());
			}
	}
	
	@Override
    // ========================= INSERT REJECTED PARCEL =========================

	public boolean insertRejectedParcel(Parcel parcel) throws NullParcelException, RepositoryException 
	{
	    
	    if (parcel == null) 
	        throw new NullParcelException("❌ Cannot insert NULL parcel into Rejected Buffer");

	    if (!isNotPresentInRejectedBuffer(parcel.getTrackingId())) {
	    	throw new RepositoryException("Parcel already Exists in the Rejected BUffer ");
	    }

	    String sql = "INSERT INTO RejectedParcel(parcelName, trackingId, location, bookingDate, quantity, parcelStatus, contact) "
	               + "VALUES (?, ?, ?, ?, ?, ?, ?)";


	    try (Connection connection = DriverManager.getConnection(Url_Name, userName, passWord);
	             PreparedStatement preparedStatement = connection.prepareStatement(sql)){
	        
            // Set rejected parcel data
	        preparedStatement.setString(1, parcel.getParcelName());
	        preparedStatement.setInt(2, parcel.getTrackingId());
	        preparedStatement.setString(3, parcel.getLocation());
	        preparedStatement.setDate(4, new java.sql.Date(parcel.getBookingDate().getTime()));
	        preparedStatement.setInt(5, parcel.getQuantity());
	        preparedStatement.setString(6, parcel.getParcelStatus().toString());
	        preparedStatement.setString(7, parcel.getContact());

	        int rows = preparedStatement.executeUpdate();
	        return rows > 0; // true if record inserted

	    } catch (SQLException e) {
	        throw new RepositoryException("DB Error while inserting rejected parcel → " + e.getMessage());
	        
	    } 
	    
	}
    // ========================= MAPPERS =========================

	public List<RejectedParcels> rejectedDBMapper(ResultSet resultSet) {
		List<RejectedParcels> parcelList = new ArrayList<>();
		RejectedParcels parcel = null;
		try {
			while (resultSet.next()) {
				parcel = new RejectedParcels();

				parcel.setParcelName(resultSet.getString("parcelName"));
				parcel.setTrackingId(resultSet.getInt("trackingId"));
				parcel.setLocation(resultSet.getString("location"));
				parcel.setBookingDate(resultSet.getDate("bookingDate"));
				parcel.setQuantity(resultSet.getInt("quantity"));
				parcel.setParcelStatus(ParcelStatus.valueOf(resultSet.getString("parcelStatus")));
				parcel.setContact(resultSet.getString("contact"));
				parcelList.add(parcel);
			}
		} catch (SQLException e) {
			System.out.println("DataBase error occured while mapping" + e.getMessage());
		}
		return parcelList;
	}
	
	public List<ReceivedParcels> receivedDBMapper(ResultSet resultSet)
	{
		List<ReceivedParcels> parcelList=new ArrayList<>();
		ReceivedParcels parcel=null;
		try 
		{
			
				while(resultSet.next())
				{
					parcel = new ReceivedParcels();
					parcel.setParcelName(resultSet.getString("parcelName"));
					parcel.setTrackingId(resultSet.getInt("trackingId"));
					parcel.setLocation(resultSet.getString("location"));
					parcel.setBookingDate(resultSet.getDate("bookingDate"));
					parcel.setQuantity(resultSet.getInt("quantity"));
					parcel.setParcelStatus(ParcelStatus.valueOf(resultSet.getString("parcelStatus")));
					parcel.setContact(resultSet.getString("contact")); 
					parcel.setStowBagId(resultSet.getInt("stowBagId"));
					parcel.setDaWorkingId(resultSet.getInt("daWorkingId"));
					parcelList.add(parcel); 
				}
			
		}
		 catch (SQLException e) {
			System.out.println("DataBase error occured while mapping"+e.getMessage());
		}
		return parcelList;
	}
	
	public List<Parcel> parcelDBMapper(ResultSet resultSet) {
		List<Parcel> parcelList = new ArrayList<>();
		Parcel parcel = null;
		try {
			
				while (resultSet.next()) {
					parcel = new Parcel();
					parcel.setParcelName(resultSet.getString("parcelName"));
					parcel.setTrackingId(resultSet.getInt("trackingId"));
					parcel.setLocation(resultSet.getString("location"));
					parcel.setBookingDate(resultSet.getDate("bookingDate"));
					parcel.setQuantity(resultSet.getInt("quantity"));
					parcel.setParcelStatus(ParcelStatus.valueOf(resultSet.getString("parcelStatus")));
					parcel.setContact(resultSet.getString("contact"));
					parcelList.add(parcel);
				}
			
		} catch (SQLException e) {
			System.out.println("DataBase error occured while Mapping " + e.getMessage());
		}
		return parcelList;
	}
    // ========================= GET ALL PARCELS =========================

	public List<RejectedParcels> getAllRejectedParcels() throws RepositoryException
	{
		String sql="select * from RejectedParcel";
		
		try  (Connection connection = DriverManager.getConnection(Url_Name, userName, passWord);
	             Statement statement = connection.createStatement();
	             ResultSet resultSet = statement.executeQuery(sql))
		{
			return rejectedDBMapper(resultSet);
		}
		catch( SQLException e)
		{
	        throw new RepositoryException("Database error while fetching rejected parcels — " + e.getMessage());
		}
		
	}

	
	
	public List<ReceivedParcels> getAllReceivedParcels() throws RepositoryException
	{
		List<ReceivedParcels> parcelList=new ArrayList<>();
		String sql="select * from ReceivedParcel";
		Connection connection = null;
		Statement statement = null;
		try 
		{
			
			connection=DriverManager.getConnection(Url_Name, userName, passWord);
			statement=connection.createStatement();
			ResultSet resultSet=statement.executeQuery(sql);
			
			
			parcelList=receivedDBMapper(resultSet);

			
			
		}
		catch( SQLException e)
		{
			 throw new RepositoryException("Database error while fetching rejected parcels — " + e.getMessage());
		}
		finally
		{
			try {
				if(Objects.nonNull(statement))
					statement.close();
			}
			catch(SQLException e){
				e.printStackTrace();
			}
			
			try {
				if(Objects.nonNull(connection))
					connection.close();
			}
			catch(SQLException e)
			{
				e.printStackTrace();
			}
		}
		
		return parcelList;
	}
	


	public List<Parcel> getAllParcels() throws RepositoryException
	{
		List<Parcel> parcelList=new ArrayList<>();
		String sql="select * from parcel";
		Connection connection = null;
		Statement statement = null;
		try 
		{
			
			connection=DriverManager.getConnection(Url_Name, userName, passWord);
			statement=connection.createStatement();
			ResultSet resultSet=statement.executeQuery(sql);
			
			parcelList=parcelDBMapper(resultSet);
	
		}
		catch(SQLException e)
		{
			 throw new RepositoryException("Database error while fetching rejected parcels — " + e.getMessage());
		}
		finally
		{
			try {
				if(Objects.nonNull(statement))
					statement.close();
			}
			catch(SQLException e){
				e.printStackTrace();
			}
			
			try {
				if(Objects.nonNull(connection))
					connection.close();
			}
			catch(SQLException e)
			{
				e.printStackTrace();
			}
		}
		
		return parcelList;
		
	}
    // ========================= CHECK IF TRACKING ID EXISTS =========================

	public boolean isNotPresentInReceivedBuffer(int trackingId) throws RepositoryException
	{
		String sql = "select * from ReceivedParcel where trackingId = ?";
		
		try (Connection connection = DriverManager.getConnection(Url_Name, userName, passWord);
	             PreparedStatement preparedStatement = connection.prepareStatement(sql)){
			
			preparedStatement.setInt(1,trackingId);
			ResultSet resultSet=preparedStatement.executeQuery();
			return !resultSet.next();
		}
		catch(SQLException e)
		{
			throw new RepositoryException("Database error while checking trackingId in ReceivedParcel — " + e.getMessage());
		}
		
		
	}
	
public boolean isNotPresentInRejectedBuffer(int trackingId)throws RepositoryException
	
	{
		String sql = "select * from RejectedParcel where trackingId = ?";
		Connection connection = null;
		PreparedStatement preparedStatement = null;
		try {
			connection = DriverManager.getConnection(Url_Name, userName, passWord);
			preparedStatement = connection.prepareStatement(sql);
			preparedStatement.setInt(1,trackingId);
			ResultSet resultSet=preparedStatement.executeQuery();
			return !resultSet.next();
		}
		catch(SQLException e)
		{
			throw new RepositoryException("Database error while checking trackingId in Rejecte Buffer — " + e.getMessage());
		}
		finally {
			try {
			if(Objects.nonNull(preparedStatement))
				preparedStatement.close();
			}
			catch(SQLException e)
			{
				e.printStackTrace();
			}
			
			try {
				if(Objects.nonNull(connection))
					connection.close();
				}
				catch(SQLException e)
				{
					e.printStackTrace();
				}
		}
		
	}
	
	 	
// ========================= ASSIGN STOW BAG =========================
	public boolean assignStowBagId(ReceivedParcels parcel) throws RepositoryException
	
	{
		
		String sql="update ReceivedParcel rp join StowBags sb on rp.location = sb.destination set rp.stowBagId=sb.stowBagId where rp.trackingId=? and rp.parcelStatus='RECEIVED'";
		Connection connection=null;
		PreparedStatement preparedStatement=null;
		
		if(parcel == null)
			throw new  RepositoryException("Cannot assign StowBagId: parcel is NULL");
		
		if (isNotPresentInReceivedBuffer(parcel.getTrackingId()))
		    throw new RepositoryException("Cannot assign StowBagId: parcel with tracking ID " 
		                                  + parcel.getTrackingId() + " not found in ReceivedBuffer");

		
		try {
			connection=DriverManager.getConnection(Url_Name, userName, passWord);
			preparedStatement=connection.prepareStatement(sql);
			preparedStatement.setInt(1, parcel.getTrackingId());
			int updatedRows=preparedStatement.executeUpdate();
			
			if(updatedRows>0)
			{
			updateStatus(parcel.getTrackingId(),ParcelStatus.STOWED.toString());
			return updatedRows>0;
			}
		}
		catch (SQLException e) {
		    throw new RepositoryException("Database error while assigning StowBagId — " + e.getMessage());
		}

		finally {
			try
			{
				if(Objects.nonNull(preparedStatement))
					preparedStatement.close();
			}
			catch(SQLException e)
			{
				e.printStackTrace();
			}
			
			try
			{
				if(Objects.nonNull(connection))
					connection.close();
			}
			catch(SQLException e)
			{
				e.printStackTrace();
			}
		}
		return false;
		
	}
    // ========================= UPDATE STATUS =========================
	public void updateStatus(int trackingId,String status) throws RepositoryException {
		String sql="update ReceivedParcel set parcelStatus=? where trackingId=?";
		Connection connection=null;
		PreparedStatement preparedStatement=null;
		if (isNotPresentInReceivedBuffer(trackingId))
		    throw new RepositoryException("Cannot apdate Status with tracking ID : " +trackingId + " not found in Buffer");
		
		
		try {
			connection=DriverManager.getConnection(Url_Name, userName, passWord);
			preparedStatement=connection.prepareStatement(sql);
			preparedStatement.setString(1, status);
			preparedStatement.setInt(2,trackingId);
			preparedStatement.executeUpdate();
			
		}
		catch(SQLException e)
		{
			throw new RepositoryException("Database error while assigning StowBagId — " + e.getMessage());

		}
		finally {
			try
			{
				if(Objects.nonNull(preparedStatement))
					preparedStatement.close();
			}
			catch(SQLException e)
			{
				e.printStackTrace();
			}
			
			try
			{
				if(Objects.nonNull(connection))
					connection.close();
			}
			catch(SQLException e)
			{
				e.printStackTrace();
			}
		}
	}
    // ========================= SEARCH PARCELS =========================
	public ReceivedParcels searchInReceivedParcelsRepo(int trackingId) throws RepositoryException {
		String sql="select * from ReceivedParcel where trackingId=?";
		Connection connection=null;
		PreparedStatement preparedStatement=null;
		ReceivedParcels parcel=null;
		
		
		    
		try {
			connection=DriverManager.getConnection(Url_Name, userName, passWord);
			preparedStatement=connection.prepareStatement(sql);
			preparedStatement.setInt(1,trackingId);
			ResultSet resultSet=preparedStatement.executeQuery();
			if(resultSet.next())
			{
				parcel=new ReceivedParcels();
				parcel.setParcelName(resultSet.getString("parcelName"));
				parcel.setTrackingId(resultSet.getInt("trackingId"));
				parcel.setLocation(resultSet.getString("location"));
				parcel.setBookingDate(resultSet.getDate("bookingDate"));
				parcel.setQuantity(resultSet.getInt("quantity"));
				parcel.setParcelStatus(ParcelStatus.valueOf(resultSet.getString("parcelStatus")));
				parcel.setContact(resultSet.getString("contact")); 
				parcel.setStowBagId(resultSet.getInt("stowBagId"));
			}
			else 
				throw new RepositoryException("Invalid TrackingId tracking ID : " +trackingId + " not found in Buffer");
		}
		catch(SQLException e)
		{
			throw new RepositoryException("Database error while fetching Parcel — " + e.getMessage());
		}
		finally {
			try
			{
				if(Objects.nonNull(preparedStatement))
					preparedStatement.close();
			}
			catch(SQLException e)
			{
				e.printStackTrace();
			}
			
			try
			{
				if(Objects.nonNull(connection))
					connection.close();
			}
			catch(SQLException e)
			{
				e.printStackTrace();
			}
		}
		return parcel;
		
	}
	
	public Parcel searchInParcelRepo(int trackingId) throws RepositoryException {
		String sql="select * from Parcel where trackingId=?";
		Connection connection=null;
		PreparedStatement preparedStatement=null;
		Parcel parcel=null;
		try {

			connection=DriverManager.getConnection(Url_Name, userName, passWord);
			preparedStatement=connection.prepareStatement(sql);
			preparedStatement.setInt(1,trackingId);
			ResultSet resultSet=preparedStatement.executeQuery();
			if(resultSet.next())
			{
				parcel=new Parcel();
				parcel.setParcelName(resultSet.getString("parcelName"));
				parcel.setTrackingId(resultSet.getInt("trackingId"));
				parcel.setLocation(resultSet.getString("location"));
				parcel.setBookingDate(resultSet.getDate("bookingDate"));
				parcel.setQuantity(resultSet.getInt("quantity"));
				parcel.setParcelStatus(ParcelStatus.valueOf(resultSet.getString("parcelStatus")));
				parcel.setContact(resultSet.getString("contact"));
				
				
				return parcel;
				
			}
			else 
				throw new RepositoryException("Invalid TrackingId tracking ID : " +trackingId + " not found in Buffer");
		
		}
		catch(SQLException e)
		{
			throw new RepositoryException("Database error while fetching Parcel — " + e.getMessage());
		}
		finally {
			try
			{
				if(Objects.nonNull(preparedStatement))
					preparedStatement.close();
			}
			catch(SQLException e)
			{
				e.printStackTrace();
			}
			
			try
			{
				if(Objects.nonNull(connection))
					connection.close();
			}
			catch(SQLException e)
			{
				e.printStackTrace();
			}
		}
		
	}
	
	public RejectedParcels searchInRejectedParcelsRepo(int trackingId) throws RepositoryException {
		String sql="select * from rejectedparcel where trackingId=?";
		Connection connection=null;
		PreparedStatement preparedStatement=null;
		RejectedParcels parcel=null;
		try {
			connection=DriverManager.getConnection(Url_Name, userName, passWord);
			preparedStatement=connection.prepareStatement(sql);
			preparedStatement.setInt(1,trackingId);
			ResultSet resultSet=preparedStatement.executeQuery();
			if(resultSet.next())
			{
				parcel=new RejectedParcels();
				parcel.setParcelName(resultSet.getString("parcelName"));
				parcel.setTrackingId(resultSet.getInt("trackingId"));
				parcel.setLocation(resultSet.getString("location"));
				parcel.setBookingDate(resultSet.getDate("bookingDate"));
				parcel.setQuantity(resultSet.getInt("quantity"));
				parcel.setParcelStatus(ParcelStatus.valueOf(resultSet.getString("parcelStatus")));
				parcel.setContact(resultSet.getString("contact"));
				
			}
			else throw new RepositoryException("Parcel not found for parcel tracking ID : " + trackingId );

		}
		catch(SQLException e)
		{
			throw new RepositoryException("Database error while fetching Parcel — " + e.getMessage());
		}
		finally {
			try
			{
				if(Objects.nonNull(preparedStatement))
					preparedStatement.close();
			}
			catch(SQLException e)
			{
				e.printStackTrace();
			}
			
			try
			{
				if(Objects.nonNull(connection))
					connection.close();
			}
			catch(SQLException e)
			{
				e.printStackTrace();
			}
		}
		return parcel;
	}
	
    // ========================= ASSIGN PARCELS TO DELIVERY AGENT =========================
	public ReceivedParcels assignParcelsToDAs(int trackingId) throws RepositoryException {
		String sql = "UPDATE ReceivedParcel rp\r\n" + "JOIN DeliveryAgents da\r\n"
				+ "  ON rp.stowBagId = da.assignedStowBagId\r\n" + "SET rp.daWorkingId = da.workingId,\r\n"
				+ "    rp.parcelStatus = 'OUT_FOR_DELIVERY',\r\n" + "     da.parcelCount = da.parcelCount + 1\r\n"
				+ "WHERE rp.trackingId = ?\r\n" + "  AND (rp.daWorkingId IS NULL OR rp.daWorkingId = 0)\r\n"
				+ "  AND rp.stowBagId is not null\r\n" + "  AND rp.parcelStatus = 'STOWED';\r\n" + " ";
		String selectSql = "SELECT * FROM ReceivedParcel WHERE trackingId = ?";

		ReceivedParcels receivedParcel = null;
		int update = 0;
		try (Connection connection = DriverManager.getConnection(Url_Name, userName, passWord);
				PreparedStatement preparedStatementUpdate = connection.prepareStatement(sql);
				PreparedStatement preparedStatementQuery = connection.prepareStatement(selectSql)) {

			preparedStatementUpdate.setInt(1, trackingId);
			update = preparedStatementUpdate.executeUpdate();

			if (update == 0) {
				searchInReceivedParcelsRepo(trackingId);
				throw new RepositoryException("Parcel " + trackingId
						+ " could not be assigned — Either: ① Wrong StowBagId OR ② No Delivery Agent available for this StowBag OR ③ Parcel is not in STOWED status");
			}

			if (update > 0) {
				preparedStatementQuery.setInt(1, trackingId);
				ResultSet resultSet = preparedStatementQuery.executeQuery();
				if (resultSet.next()) {
					receivedParcel = new ReceivedParcels();
					receivedParcel.setParcelName(resultSet.getString("parcelName"));
					receivedParcel.setTrackingId(resultSet.getInt("trackingId"));
					receivedParcel.setLocation(resultSet.getString("location"));
					receivedParcel.setBookingDate(resultSet.getDate("bookingDate"));
					receivedParcel.setQuantity(resultSet.getInt("quantity"));
					receivedParcel.setParcelStatus(ParcelStatus.valueOf(resultSet.getString("parcelStatus")));
					receivedParcel.setContact(resultSet.getString("contact"));
					receivedParcel.setStowBagId(resultSet.getInt("stowBagId"));
					receivedParcel.setDaWorkingId(resultSet.getInt("daWorkingId"));

				} else
					throw new RepositoryException("Parcel with tracking ID " + trackingId + " not found after update.");

			}
		} catch (RepositoryException e) {
			throw new RepositoryException("SQL ERROR for Parcel " + trackingId + " → " + e.getMessage());

		} catch (SQLException e) {
			throw new RepositoryException(e.getMessage()); // keep original message

		}

		return receivedParcel;

	}
    // ========================= MARK AS DELIVERED =========================

	public ReceivedParcels updateParcelStatusAsDelivered(int trackingId) throws RepositoryException {
		String sql = "UPDATE ReceivedParcel rp\r\n" + "SET rp.parcelStatus = 'DELIVERED'\r\n"
				+ ", rp.deliveredDate = CURRENT_DATE\r\n" + "WHERE rp.trackingId = ?\r\n"
				+ "  AND rp.parcelStatus = 'OUT_FOR_DELIVERY';\r\n" + " ";

		String selectSql = "SELECT * FROM ReceivedParcel WHERE trackingId = ?";

		ReceivedParcels receivedParcel = null;

		try (Connection connection = DriverManager.getConnection(Url_Name, userName, passWord);
				PreparedStatement preparedStatementUpdate = connection.prepareStatement(sql);
				PreparedStatement preparedStatementQuery = connection.prepareStatement(selectSql)) {

			preparedStatementUpdate.setInt(1, trackingId);

			int update = preparedStatementUpdate.executeUpdate();
			if (update == 0) {
				return searchInReceivedParcelsRepo(trackingId); // return existing parcel
			}

			preparedStatementQuery.setInt(1, trackingId);
			ResultSet resultSet = preparedStatementQuery.executeQuery();
			if (resultSet.next()) {
				receivedParcel = new ReceivedParcels();
				receivedParcel.setParcelName(resultSet.getString("parcelName"));
				receivedParcel.setTrackingId(resultSet.getInt("trackingId"));
				receivedParcel.setLocation(resultSet.getString("location"));
				receivedParcel.setBookingDate(resultSet.getDate("bookingDate"));
				receivedParcel.setQuantity(resultSet.getInt("quantity"));
				receivedParcel.setParcelStatus(ParcelStatus.valueOf(resultSet.getString("parcelStatus")));
				receivedParcel.setContact(resultSet.getString("contact"));
				receivedParcel.setStowBagId(resultSet.getInt("stowBagId"));
				receivedParcel.setDaWorkingId(resultSet.getInt("daWorkingId"));
				receivedParcel.setDeliveryDate(resultSet.getDate("deliveredDate"));

			} else
				throw new RepositoryException("Parcel with tracking ID " + trackingId + " not found after update.");

		} catch (SQLException e) {
			throw new RepositoryException("DataBase error while updating: " + trackingId + e.getMessage());
		}

		return receivedParcel;
	}
	
	
}

