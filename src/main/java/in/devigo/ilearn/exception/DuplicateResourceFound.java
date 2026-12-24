package in.devigo.ilearn.exception;

public class DuplicateResourceFound extends RuntimeException {
    public DuplicateResourceFound(String message) {
        super(message);
    }
}
