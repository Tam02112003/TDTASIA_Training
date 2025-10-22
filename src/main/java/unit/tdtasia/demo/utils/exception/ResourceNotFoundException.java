package unit.tdtasia.demo.utils.exception;

import lombok.Getter;

/**
 * Generic exception indicating that a requested resource was not found.
 * To show a custom message, provide it when throwing the exception.
 * Can be used in service or controller layers for Product, User, Order...
 */

@Getter
public class ResourceNotFoundException extends RuntimeException {

    private final String resourceName;
    private final Object resourceId;

    /** Constructor with resource name and id to create a default message */
    public ResourceNotFoundException(String resourceName, Object resourceId) {
        super(String.format("%s with id %s not found", resourceName, resourceId));
        this.resourceName = resourceName;
        this.resourceId = resourceId;
    }

    public ResourceNotFoundException(String message, String resourceName, Object resourceId) {
        super(message);
        this.resourceName = resourceName;
        this.resourceId = resourceId;
    }

}
