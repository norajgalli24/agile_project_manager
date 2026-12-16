package com.projet_agile.agile_project_manager.exception;

// Levée quand une règle de gestion est violée (ex. supprimer l'Epic par défaut).
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}