package com.lynk.backend.service;

import com.lynk.backend.dto.CreateActivityRequest;
import com.lynk.backend.model.Activity;

public interface ActivityCreator {
    Activity create(CreateActivityRequest request);
}