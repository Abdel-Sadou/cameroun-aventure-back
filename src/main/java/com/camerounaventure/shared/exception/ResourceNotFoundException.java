package com.camerounaventure.shared.exception;

public class ResourceNotFoundException extends BusinessException {

    public ResourceNotFoundException(String resource, String id) {
        super("Ressource introuvable : " + resource + " avec id " + id, "RESOURCE_NOT_FOUND", 404);
    }
}
