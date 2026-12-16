package com.projet_agile.agile_project_manager.exception;

// Levée quand on cherche une ressource qui n'existe pas (id inconnu).
// RuntimeException : pas besoin de "throws" partout.
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}