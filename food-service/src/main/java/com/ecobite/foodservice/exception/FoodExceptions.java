package com.ecobite.foodservice.exception;

/**
 * All food-service business exceptions in one file. Each one is mapped to an HTTP status
 * in {@link GlobalExceptionHandler}.
 * Import what you need, e.g. {@code import com.ecobite.foodservice.exception.FoodExceptions.ListingNotFoundException;}
 */
public final class FoodExceptions {

    private FoodExceptions() {
    }

    /** Maps to HTTP 404. */
    public static class ListingNotFoundException extends RuntimeException {
        public ListingNotFoundException(Long id) {
            super("Listing not found: " + id);
        }

        public ListingNotFoundException(String message) {
            super(message);
        }
    }

    /** Maps to HTTP 404. */
    public static class ClaimNotFoundException extends RuntimeException {
        public ClaimNotFoundException(Long id) {
            super("Claim not found: " + id);
        }

        public ClaimNotFoundException(String message) {
            super(message);
        }
    }

    /** Maps to HTTP 404 (also used when a charity id is unknown). */
    public static class DonorNotFoundException extends RuntimeException {
        public DonorNotFoundException(String message) {
            super(message);
        }
    }

    /** Maps to HTTP 403 (also used when a charity is not verified). */
    public static class DonorNotVerifiedException extends RuntimeException {
        public DonorNotVerifiedException(String message) {
            super(message);
        }
    }

    /** Maps to HTTP 409. */
    public static class ListingNotAvailableException extends RuntimeException {
        public ListingNotAvailableException(String message) {
            super(message);
        }
    }

    /** Maps to HTTP 410. */
    public static class FoodExpiredException extends RuntimeException {
        public FoodExpiredException(String message) {
            super(message);
        }
    }

    /** Maps to HTTP 503. */
    public static class ServiceUnavailableException extends RuntimeException {
        public ServiceUnavailableException(String message) {
            super(message);
        }
    }
}
