package tech.pijuskanti.truck_management_system.exception;

public class TripNotFoundException extends RuntimeException{

	public TripNotFoundException(String message) {
		super(message);
	}
}
