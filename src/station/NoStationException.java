package station;

public class NoStationException extends Exception {
    private static final long serialVersionUID = 1L;

    public NoStationException(int carId) {
        super("No station can take car " + carId);
    }
}