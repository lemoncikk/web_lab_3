package model;

import jakarta.persistence.*;

import java.io.Serializable;
import java.time.Instant;

@Entity
@Table(name = "idempotency_key")
@IdClass(IdempotencyKey.Pk.class)
public class IdempotencyKey {

    @Id
    @Column(name = "user_id", nullable = false, updatable = false)
    private Long userId;

    @Id
    @Column(name = "idem_key", nullable = false, updatable = false, length = 255)
    private String idemKey;

    @Column(name = "payload_hash", nullable = false, updatable = false, length = 64, columnDefinition = "CHAR(64)")
    private String payloadHash;

    @Column(name = "response_body", nullable = false, updatable = false)
    private String responseBody;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected IdempotencyKey() { }

    public IdempotencyKey(Long userId, String idemKey, String payloadHash, String responseBody) {
        this.userId = userId;
        this.idemKey = idemKey;
        this.payloadHash = payloadHash;
        this.responseBody = responseBody;
        this.createdAt = Instant.now();
    }

    public Long getUserId() { return userId; }
    public String getIdemKey() { return idemKey; }
    public String getPayloadHash() { return payloadHash; }
    public String getResponseBody() { return responseBody; }

    public static class Pk implements Serializable {
        private Long userId;
        private String idemKey;

        public Pk() { }
        public Pk(Long userId, String idemKey) { this.userId = userId; this.idemKey = idemKey; }

        @Override public boolean equals(Object o) {
            return o instanceof Pk p && java.util.Objects.equals(userId, p.userId)
                    && java.util.Objects.equals(idemKey, p.idemKey);
        }
        @Override public int hashCode() { return java.util.Objects.hash(userId, idemKey); }
    }
}