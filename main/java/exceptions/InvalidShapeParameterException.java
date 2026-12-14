package exceptions;

public class InvalidShapeParameterException extends RuntimeException {
    public InvalidShapeParameterException(String message) {
        super(message);
    }
}
