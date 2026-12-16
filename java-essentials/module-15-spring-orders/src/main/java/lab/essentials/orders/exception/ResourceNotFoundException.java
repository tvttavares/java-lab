package lab.essentials.orders.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String kind, long id) {
        super(kind + " " + id + " was not found");
    }
}
