package com.example.catalogservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AttributeDto {
    private Long id;

    @NotBlank(message = "Attribute name is required")
    @Size(max = 100)
    private String attributeName;

    @NotBlank(message = "Attribute value is required")
    @Size(max = 255)
    private String attributeValue;
}