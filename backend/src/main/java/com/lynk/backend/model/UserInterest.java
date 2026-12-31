package com.lynk.backend.model;
import jakarta.persistence.*;
import java.util.UUID;
@Entity @Table(name = "user_interests") @IdClass(UserInterestId.class)
public class UserInterest {
    @Id @Column(name = "user_id", nullable = false) private UUID userId;
    @Id @Column(name = "interest_id", nullable = false) private Integer interestId;
    protected UserInterest() {}
    public UserInterest(UUID userId, Integer interestId) { this.userId = userId; this.interestId = interestId; }
    public UUID getUserId() { return userId; }
    public Integer getInterestId() { return interestId; }
}
