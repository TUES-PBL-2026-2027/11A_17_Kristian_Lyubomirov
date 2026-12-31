package com.lynk.backend.model;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;
public class UserInterestId implements Serializable {
    public UUID userId;
    public Integer interestId;
    public UserInterestId() {}
    public UserInterestId(UUID userId, Integer interestId) { this.userId = userId; this.interestId = interestId; }
    @Override public boolean equals(Object other) { return other instanceof UserInterestId that && Objects.equals(userId, that.userId) && Objects.equals(interestId, that.interestId); }
    @Override public int hashCode() { return Objects.hash(userId, interestId); }
}
