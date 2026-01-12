package tech.pijuskanti.truck_management_system.exception;

public class TruckNotFoundException extends RuntimeException{
	
	public TruckNotFoundException(String messasge) {
		super(messasge);
	}
}
