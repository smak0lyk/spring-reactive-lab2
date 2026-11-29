package org.example.lb2.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Data
@NoArgsConstructor
@Table("message")
public class Message {
    @Id
    private Long id;

    @NotBlank
    @Size(max = 1024)
    private String data;

    public Message(String data) {
        this.data = data;
    }
}
