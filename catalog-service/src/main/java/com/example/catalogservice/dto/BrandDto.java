package com.example.catalogservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BrandDto {
    private Long id;

    @NotBlank(message = "Brand code is required")
    @Size(max = 50)
    private String code;

    @NotBlank(message = "Brand name is required")
    @Size(max = 100)
    private String name;

    private String logoUrl;

    private String description;
}
