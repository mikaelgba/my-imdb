package search.exception;

public class TitleNotFoundException extends RuntimeException {

    public TitleNotFoundException(String titleId) {
        super("Título não encontrado no índice de busca: " + titleId);
    }
}
