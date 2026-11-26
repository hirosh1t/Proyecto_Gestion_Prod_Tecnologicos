package app.exception;

import java.sql.SQLException;

public class DataAccessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DataAccessException(SQLException causa) {
        super(causa.getMessage(), causa);
    }
}
