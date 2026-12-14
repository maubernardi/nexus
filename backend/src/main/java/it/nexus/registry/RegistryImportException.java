package it.nexus.registry;

import java.io.Serial;

/** Importazione che non può partire (cartella mancante o senza file): il messaggio dice cosa fare. */
public class RegistryImportException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    public RegistryImportException(String message) {
        super(message);
    }
}
