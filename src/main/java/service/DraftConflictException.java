package service;

public class DraftConflictException extends RuntimeException {
    private Long currentVersion;

    public DraftConflictException(String message, Long currentVersion) {
        super(message);
        this.currentVersion = currentVersion;
    }

    public Long getCurrentVersion() {
        return currentVersion;
    }
}
