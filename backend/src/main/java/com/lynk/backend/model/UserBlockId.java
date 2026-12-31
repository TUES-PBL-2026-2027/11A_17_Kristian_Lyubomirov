package com.lynk.backend.model;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;
public class UserBlockId implements Serializable {
    public UUID blockerId;
    public UUID blockedId;
    public UserBlockId() {}
    public UserBlockId(UUID blockerId, UUID blockedId) { this.blockerId = blockerId; this.blockedId = blockedId; }
    @Override public boolean equals(Object other) { return other instanceof UserBlockId that && Objects.equals(blockerId, that.blockerId) && Objects.equals(blockedId, that.blockedId); }
    @Override public int hashCode() { return Objects.hash(blockerId, blockedId); }
}
