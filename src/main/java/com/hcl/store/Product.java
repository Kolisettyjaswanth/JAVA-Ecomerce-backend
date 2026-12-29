package com.hcl.store;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "product_ids")
    @SequenceGenerator(name = "product_ids", sequenceName = "product_ids", initialValue = 21, allocationSize = 1)
    public Long id;

    @NotBlank @Size(max = 255)
    public String title;

    @NotNull @PositiveOrZero @Digits(integer = 10, fraction = 2)
    @Column(precision = 12, scale = 2)
    public BigDecimal price;

    @NotBlank @Size(max = 4000)
    @Column(length = 4000)
    public String description;

    @NotBlank @Size(max = 255)
    public String category;

    @NotBlank @Size(max = 2048) @Pattern(regexp = "https?://\\S+")
    @Column(length = 2048)
    public String image;

    @Embedded @Valid @NotNull
    public Rating rating;

    @Embeddable
    public static class Rating {
        @NotNull @DecimalMin("0") @DecimalMax("5") @Digits(integer = 1, fraction = 2)
        @Column(name = "rating_rate", precision = 3, scale = 2)
        public BigDecimal rate;

        @NotNull @PositiveOrZero
        @Column(name = "rating_count")
        public Integer count;
    }
}
