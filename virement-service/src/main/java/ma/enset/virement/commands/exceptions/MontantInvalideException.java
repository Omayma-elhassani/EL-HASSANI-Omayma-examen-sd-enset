package ma.enset.virement.commands.exceptions;

public class MontantInvalideException extends RuntimeException {
    public MontantInvalideException(String message) {
        super(message);
    }
}
