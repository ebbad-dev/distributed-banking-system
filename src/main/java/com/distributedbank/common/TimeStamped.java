package com.distributedbank.common;

import java.time.LocalDateTime;
public interface TimeStamped {

    LocalDateTime getCreatedAt();

    LocalDateTime getUpdatedAt();
}
//Represents objects that track creation and update time.
