package org.example.lb2.entity;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.AssertTrue;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.LocalDateTime;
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

    @Size(max = 200)
    private String address = "";

    @Size(max = 60)
    private String workScope = "Локальна робота";

    private LocalDateTime desiredAt;

    @Size(max = 100)
    private String brigade;

    @NotNull
    @Pattern(regexp = "NEW|PLANNED|DONE")
    private String status = "NEW";

    @JsonIgnore
    @AssertTrue(message = "A planned or completed request needs a brigade and execution time")
    public boolean isPlanningValid() {
        return "NEW".equals(status) || (brigade != null && !brigade.isBlank() && desiredAt != null);
    }
}
