package com.ratnesh.distributedbuildly.intelligenceservice.entity;

import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
@Getter
@Setter
@EqualsAndHashCode
@Embeddable
public class ChatSessionId implements Serializable {
    Long projectId;
    Long userId;
}
