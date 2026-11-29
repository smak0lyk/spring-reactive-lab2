package org.example.lb2.entity;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Table("service_requests")
public class ServiceRequest {
    @Id
    private Long id;

    @NotNull
    @Positive
    private Long clientId;

    @NotNull
    @Positive
    private Long categoryId;

    private String description;
}
