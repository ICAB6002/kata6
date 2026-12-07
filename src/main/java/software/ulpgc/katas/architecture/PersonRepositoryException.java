package software.ulpgc.katas.architecture;

public class PersonRepositoryException extends RuntimeException {
    public PersonRepositoryException(String message, Throwable cause) {
        super(message, cause);
    }
}