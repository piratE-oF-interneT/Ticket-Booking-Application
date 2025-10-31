package com.shared.events;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InterviewScheduledEvent {

    private String name;

    private Long applicationId;

    private String companyName;

    private String email;

    private String message;

}
